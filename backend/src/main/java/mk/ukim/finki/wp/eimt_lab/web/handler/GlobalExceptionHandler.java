package mk.ukim.finki.wp.eimt_lab.web.handler;

import io.jsonwebtoken.JwtException;
import java.util.LinkedHashMap;
import java.util.Map;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.AuthorNotFoundException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.BookNotFoundException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.CountryNotFoundException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.IncorrectPasswordException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.InsufficientStockException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.LibraryUserNotFoundException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.UserNotFoundException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.UsernameAlreadyExistsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({
            AuthorNotFoundException.class,
            BookNotFoundException.class,
            CountryNotFoundException.class,
            LibraryUserNotFoundException.class
    })
    public ProblemDetail handleNotFound(RuntimeException exception) {
        return problem(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler({UsernameAlreadyExistsException.class, InsufficientStockException.class})
    public ProblemDetail handleConflict(RuntimeException exception) {
        return problem(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity() {
        return problem(HttpStatus.CONFLICT, "The operation conflicts with existing data.");
    }

    @ExceptionHandler({UserNotFoundException.class, IncorrectPasswordException.class})
    public ProblemDetail handleBadCredentials() {
        return problem(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
    }

    @ExceptionHandler({JwtException.class, AuthenticationException.class})
    public ProblemDetail handleUnauthenticated() {
        return problem(HttpStatus.UNAUTHORIZED, "A valid token is required.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied() {
        return problem(HttpStatus.FORBIDDEN, "You do not have permission to perform this action.");
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail handleUnknownProperty(PropertyReferenceException exception) {
        return problem(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail body = exception.getBody();
        body.setDetail("Validation failed.");
        body.setProperty("errors", errors);
        return handleExceptionInternal(exception, body, headers, status, request);
    }

    private ProblemDetail problem(HttpStatus status, String detail) {
        return ProblemDetail.forStatusAndDetail(status, detail);
    }
}

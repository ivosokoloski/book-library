package mk.ukim.finki.wp.eimt_lab.web.controller;

import jakarta.validation.Valid;
import java.util.List;
import mk.ukim.finki.wp.eimt_lab.model.domain.User;
import mk.ukim.finki.wp.eimt_lab.model.dto.CreateUserDto;
import mk.ukim.finki.wp.eimt_lab.model.dto.DisplayUserDto;
import mk.ukim.finki.wp.eimt_lab.model.dto.LoginUserRequestDto;
import mk.ukim.finki.wp.eimt_lab.model.dto.LoginUserResponseDto;
import mk.ukim.finki.wp.eimt_lab.model.dto.RegisterUserRequestDto;
import mk.ukim.finki.wp.eimt_lab.model.dto.RegisterUserResponseDto;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.LibraryUserNotFoundException;
import mk.ukim.finki.wp.eimt_lab.service.application.UserApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserApplicationService userApplicationService;

    public UserController(UserApplicationService userApplicationService) {
        this.userApplicationService = userApplicationService;
    }

    @GetMapping
    public List<DisplayUserDto> findAll() {
        return userApplicationService.findAll();
    }

    @GetMapping("/{id}")
    public DisplayUserDto findById(@PathVariable Long id) {
        return userApplicationService
                .findById(id)
                .orElseThrow(() -> new LibraryUserNotFoundException(id));
    }

    @GetMapping("/me")
    public RegisterUserResponseDto me(@AuthenticationPrincipal User user) {
        return RegisterUserResponseDto.from(user);
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponseDto> register(
            @Valid @RequestBody RegisterUserRequestDto registerUserRequestDto
    ) {
        return userApplicationService
                .register(registerUserRequestDto)
                .map(user -> ResponseEntity.status(HttpStatus.CREATED).body(user))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping("/login")
    public ResponseEntity<LoginUserResponseDto> login(@Valid @RequestBody LoginUserRequestDto loginUserRequestDto) {
        return userApplicationService
                .login(loginUserRequestDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public DisplayUserDto update(@PathVariable Long id, @Valid @RequestBody CreateUserDto createUserDto) {
        return userApplicationService
                .update(id, createUserDto)
                .orElseThrow(() -> new LibraryUserNotFoundException(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        userApplicationService
                .deleteById(id)
                .orElseThrow(() -> new LibraryUserNotFoundException(id));
        return ResponseEntity.noContent().build();
    }
}

package mk.ukim.finki.wp.eimt_lab.model.exceptions;

public class AuthorNotFoundException extends RuntimeException {
    public AuthorNotFoundException(Long id) {
        super("An author with id %d does not exist.".formatted(id));
    }
}

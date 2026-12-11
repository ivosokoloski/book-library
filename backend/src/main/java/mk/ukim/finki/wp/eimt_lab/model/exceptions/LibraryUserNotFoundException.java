package mk.ukim.finki.wp.eimt_lab.model.exceptions;

public class LibraryUserNotFoundException extends RuntimeException {
    public LibraryUserNotFoundException(Long id) {
        super("A user with id %d does not exist.".formatted(id));
    }
}

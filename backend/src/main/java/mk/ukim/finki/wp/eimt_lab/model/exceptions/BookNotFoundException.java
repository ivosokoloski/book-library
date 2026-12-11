package mk.ukim.finki.wp.eimt_lab.model.exceptions;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(Long id) {
        super("A book with id %d does not exist.".formatted(id));
    }
}

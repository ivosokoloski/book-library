package mk.ukim.finki.wp.eimt_lab.model.exceptions;

public class CountryNotFoundException extends RuntimeException {
    public CountryNotFoundException(Long id) {
        super("A country with id %d does not exist.".formatted(id));
    }
}

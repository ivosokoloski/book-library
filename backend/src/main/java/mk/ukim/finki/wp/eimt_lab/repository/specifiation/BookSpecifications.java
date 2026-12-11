package mk.ukim.finki.wp.eimt_lab.repository.specifiation;

import jakarta.persistence.criteria.Predicate;
import mk.ukim.finki.wp.eimt_lab.model.domain.Book;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookCategory;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookState;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class BookSpecifications {
    public static Specification<Book> filterBy(BookCategory category, BookState state, Long authorId, Boolean available) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            if (state != null) {
                predicates.add(cb.equal(root.get("state"), state));
            }

            if (authorId != null) {
                predicates.add(cb.equal(root.get("author").get("id"), authorId));
            }

            if (available != null) {
                predicates.add(cb.equal(root.get("rented"), !available));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

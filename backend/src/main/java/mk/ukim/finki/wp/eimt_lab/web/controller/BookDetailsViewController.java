package mk.ukim.finki.wp.eimt_lab.web.controller;

import java.util.List;
import mk.ukim.finki.wp.eimt_lab.model.view.BookDetailsView;
import mk.ukim.finki.wp.eimt_lab.service.domain.BookDetailsViewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/book-details")
public class BookDetailsViewController {
    private final BookDetailsViewService bookDetailsViewService;

    public BookDetailsViewController(BookDetailsViewService bookDetailsViewService) {
        this.bookDetailsViewService = bookDetailsViewService;
    }

    @GetMapping
    public List<BookDetailsView> findAll() {
        return bookDetailsViewService.findAll();
    }

    @GetMapping("/search")
    public List<BookDetailsView> findByAuthor(@RequestParam String authorName) {
        return bookDetailsViewService.findByAuthorName(authorName);
    }
}

package mk.ukim.finki.wp.eimt_lab.service.domain.impl;

import java.util.List;
import mk.ukim.finki.wp.eimt_lab.model.view.BookDetailsView;
import mk.ukim.finki.wp.eimt_lab.repository.BookDetailsViewRepository;
import mk.ukim.finki.wp.eimt_lab.service.domain.BookDetailsViewService;
import org.springframework.stereotype.Service;

@Service
public class BookDetailsViewServiceImpl implements BookDetailsViewService {
    private final BookDetailsViewRepository bookDetailsViewRepository;

    public BookDetailsViewServiceImpl(BookDetailsViewRepository bookDetailsViewRepository) {
        this.bookDetailsViewRepository = bookDetailsViewRepository;
    }

    @Override
    public List<BookDetailsView> findAll() {
        return bookDetailsViewRepository.findAll();
    }

    @Override
    public List<BookDetailsView> findByAuthorName(String authorName) {
        return bookDetailsViewRepository.findAllByAuthorFullNameContaining(authorName);
    }
}

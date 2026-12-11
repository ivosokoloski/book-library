package mk.ukim.finki.wp.eimt_lab.service.domain.impl;

import java.util.List;
import java.util.Map;
import mk.ukim.finki.wp.eimt_lab.repository.BookLendingRepository;
import mk.ukim.finki.wp.eimt_lab.service.domain.StatisticsService;
import org.springframework.stereotype.Service;

@Service
public class StatisticsServiceImpl implements StatisticsService {
    private final BookLendingRepository bookLendingRepository;

    public StatisticsServiceImpl(BookLendingRepository bookLendingRepository) {
        this.bookLendingRepository = bookLendingRepository;
    }

    @Override
    public List<Map<String, Object>> findMostPopularBooks() {
        return bookLendingRepository.findMostPopularBooks();
    }

    @Override
    public List<Map<String, Object>> findMostPopularAuthors() {
        return bookLendingRepository.findMostPopularAuthors();
    }

    @Override
    public List<Map<String, Object>> findTopUsers() {
        return bookLendingRepository.findTopUsers();
    }
}

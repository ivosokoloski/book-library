package mk.ukim.finki.wp.eimt_lab.web.controller;

import java.util.List;
import java.util.Map;
import mk.ukim.finki.wp.eimt_lab.service.domain.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/popular-books")
    public List<Map<String, Object>> getMostPopularBooks() {
        return statisticsService.findMostPopularBooks();
    }

    @GetMapping("/popular-authors")
    public List<Map<String, Object>> getMostPopularAuthors() {
        return statisticsService.findMostPopularAuthors();
    }

    @GetMapping("/top-users")
    public List<Map<String, Object>> getTopUsers() {
        return statisticsService.findTopUsers();
    }
}

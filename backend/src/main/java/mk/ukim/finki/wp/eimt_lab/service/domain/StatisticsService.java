package mk.ukim.finki.wp.eimt_lab.service.domain;

import java.util.List;
import java.util.Map;

public interface StatisticsService {
    List<Map<String, Object>> findMostPopularBooks();

    List<Map<String, Object>> findMostPopularAuthors();

    List<Map<String, Object>> findTopUsers();
}

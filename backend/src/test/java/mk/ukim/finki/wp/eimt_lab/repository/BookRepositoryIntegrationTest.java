package mk.ukim.finki.wp.eimt_lab.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import mk.ukim.finki.wp.eimt_lab.model.domain.ActivityLog;
import mk.ukim.finki.wp.eimt_lab.model.domain.Book;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookCategory;
import mk.ukim.finki.wp.eimt_lab.model.domain.User;
import mk.ukim.finki.wp.eimt_lab.repository.specifiation.BookSpecifications;
import mk.ukim.finki.wp.eimt_lab.service.application.BookApplicationService;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
class BookRepositoryIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("jwt.secret", () -> "dGVzdC1vbmx5LWtleS10ZXN0LW9ubHkta2V5LTEyMzQ=");
    }

    @Autowired
    private Flyway flyway;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private BookApplicationService bookApplicationService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Test
    void allMigrationsAreApplied() {
        assertThat(flyway.info().pending()).isEmpty();
        assertThat(Arrays.stream(flyway.info().applied())).hasSize(10);
    }

    @Test
    void findsBooksByCountry() {
        assertThat(bookRepository.findAllByCountryNative("Macedonia"))
                .extracting(Book::getName)
                .containsExactly("Pirej");
    }

    @Test
    void filtersBooksByCategory() {
        var specification = BookSpecifications.filterBy(BookCategory.CLASSICS, null, null, null);

        assertThat(bookRepository.findAll(specification, PageRequest.of(0, 10)))
                .extracting(Book::getName)
                .containsExactlyInAnyOrder("Clean Code", "Spring in Action");
    }

    @Test
    void rentingBookWritesActivityLog() {
        User user = userRepository.findAll().getFirst();
        Book book = bookRepository.findAllByCountryNative("USA").getFirst();

        bookApplicationService.rentBook(book.getId(), user.getId());

        assertThat(activityLogRepository.findAll())
                .extracting(ActivityLog::getBookName)
                .contains(book.getName());
    }
}

package mk.ukim.finki.wp.eimt_lab.web.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import mk.ukim.finki.wp.eimt_lab.model.domain.ActivityLog;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookCategory;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookState;
import mk.ukim.finki.wp.eimt_lab.model.dto.CreateBookDto;
import mk.ukim.finki.wp.eimt_lab.model.dto.DisplayBookDto;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.BookNotFoundException;
import mk.ukim.finki.wp.eimt_lab.model.projection.BookExtendedProjection;
import mk.ukim.finki.wp.eimt_lab.service.application.BookApplicationService;
import mk.ukim.finki.wp.eimt_lab.service.domain.ActivityLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookApplicationService bookApplicationService;
    private final ActivityLogService activityLogService;

    public BookController(BookApplicationService bookApplicationService, ActivityLogService activityLogService) {
        this.bookApplicationService = bookApplicationService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/{id}")
    public DisplayBookDto findById(@PathVariable Long id) {
        return bookApplicationService
                .findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    @GetMapping
    public List<DisplayBookDto> findAll() {
        return bookApplicationService.findAll();
    }

    @PostMapping
    public ResponseEntity<DisplayBookDto> create(@Valid @RequestBody CreateBookDto createBookDto) {
        DisplayBookDto created = bookApplicationService.create(createBookDto);
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public DisplayBookDto update(@PathVariable Long id, @Valid @RequestBody CreateBookDto createBookDto) {
        return bookApplicationService
                .update(id, createBookDto)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        bookApplicationService
                .deleteById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paginated")
    public Page<DisplayBookDto> search(
            @RequestParam(required = false) BookCategory category,
            @RequestParam(required = false) BookState state,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy
    ) {
        return bookApplicationService.findAll(category, state, authorId, available, page, size, sortBy);
    }

    @GetMapping("/projected")
    public Page<BookExtendedProjection> findAllProjected(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return bookApplicationService.findAllProjected(PageRequest.of(page, size));
    }

    @GetMapping("/by-country")
    public List<DisplayBookDto> findAllByCountry(@RequestParam String countryName) {
        return bookApplicationService.findAllByCountry(countryName);
    }

    @GetMapping("/more-than-copies")
    public List<DisplayBookDto> findAllWithMoreCopiesThan(@RequestParam int count) {
        return bookApplicationService.findAllWithMoreCopiesThan(count);
    }

    @PostMapping("/rent/{id}")
    public ResponseEntity<Void> rentBook(@PathVariable Long id, @RequestParam Long userId) {
        bookApplicationService.rentBook(id, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/logs")
    public Page<ActivityLog> getActivityLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return activityLogService.findAll(PageRequest.of(page, size));
    }
}

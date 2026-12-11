package mk.ukim.finki.wp.eimt_lab.web.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import mk.ukim.finki.wp.eimt_lab.model.domain.ActivityLog;
import mk.ukim.finki.wp.eimt_lab.model.dto.CreateAuthorDto;
import mk.ukim.finki.wp.eimt_lab.model.dto.DisplayAuthorDto;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.AuthorNotFoundException;
import mk.ukim.finki.wp.eimt_lab.service.application.AuthorApplicationService;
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
@RequestMapping("/api/authors")
public class AuthorController {
    private final AuthorApplicationService authorApplicationService;
    private final ActivityLogService activityLogService;

    public AuthorController(AuthorApplicationService authorApplicationService, ActivityLogService activityLogService) {
        this.authorApplicationService = authorApplicationService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/{id}")
    public DisplayAuthorDto findById(@PathVariable Long id) {
        return authorApplicationService
                .findById(id)
                .orElseThrow(() -> new AuthorNotFoundException(id));
    }

    @GetMapping
    public List<DisplayAuthorDto> findAll() {
        return authorApplicationService.findAll();
    }

    @PostMapping
    public ResponseEntity<DisplayAuthorDto> create(@Valid @RequestBody CreateAuthorDto createAuthorDto) {
        DisplayAuthorDto created = authorApplicationService.create(createAuthorDto);
        return ResponseEntity.created(URI.create("/api/authors/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public DisplayAuthorDto update(@PathVariable Long id, @Valid @RequestBody CreateAuthorDto createAuthorDto) {
        return authorApplicationService
                .update(id, createAuthorDto)
                .orElseThrow(() -> new AuthorNotFoundException(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        authorApplicationService
                .deleteById(id)
                .orElseThrow(() -> new AuthorNotFoundException(id));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/logs")
    public Page<ActivityLog> getActivityLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return activityLogService.findAll(PageRequest.of(page, size));
    }
}

package mk.ukim.finki.wp.eimt_lab.web.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import mk.ukim.finki.wp.eimt_lab.model.domain.ActivityLog;
import mk.ukim.finki.wp.eimt_lab.model.dto.CreateCountryDto;
import mk.ukim.finki.wp.eimt_lab.model.dto.DisplayCountryDto;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.CountryNotFoundException;
import mk.ukim.finki.wp.eimt_lab.service.application.CountryApplicationService;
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
@RequestMapping("/api/countries")
public class CountryController {
    private final CountryApplicationService countryApplicationService;
    private final ActivityLogService activityLogService;

    public CountryController(CountryApplicationService countryApplicationService, ActivityLogService activityLogService) {
        this.countryApplicationService = countryApplicationService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/{id}")
    public DisplayCountryDto findById(@PathVariable Long id) {
        return countryApplicationService
                .findById(id)
                .orElseThrow(() -> new CountryNotFoundException(id));
    }

    @GetMapping
    public List<DisplayCountryDto> findAll() {
        return countryApplicationService.findAll();
    }

    @PostMapping
    public ResponseEntity<DisplayCountryDto> create(@Valid @RequestBody CreateCountryDto createCountryDto) {
        DisplayCountryDto created = countryApplicationService.create(createCountryDto);
        return ResponseEntity.created(URI.create("/api/countries/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public DisplayCountryDto update(@PathVariable Long id, @Valid @RequestBody CreateCountryDto createCountryDto) {
        return countryApplicationService
                .update(id, createCountryDto)
                .orElseThrow(() -> new CountryNotFoundException(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        countryApplicationService
                .deleteById(id)
                .orElseThrow(() -> new CountryNotFoundException(id));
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

package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/film-entries")
@Validated
public class FilmEntryController {

    private final FilmEntryService filmEntryService;

    public FilmEntryController(FilmEntryService filmEntryService) {
        this.filmEntryService = filmEntryService;
    }

    @PostMapping
    public ResponseEntity<FilmEntryResponse> create(@Valid @RequestBody FilmEntryCreateRequest request) {
        FilmEntryResponse response = filmEntryService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/film-entries/" + response.id())).body(response);
    }

    @GetMapping
    public FilmEntryPageResponse list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return FilmEntryPageResponse.from(filmEntryService.list(page, size), response -> response);
    }

    @GetMapping("/search")
    public FilmEntryPageResponse findByTag(
            @RequestParam @NotBlank @Size(max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return FilmEntryPageResponse.from(filmEntryService.findByTag(tag, page, size), response -> response);
    }

    @GetMapping("/owners/{ownerId}")
    public FilmEntryPageResponse findByOwner(
            @PathVariable @Min(1) Long ownerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return FilmEntryPageResponse.from(filmEntryService.findByOwner(ownerId, page, size), response -> response);
    }

    @GetMapping("/{id}")
    public FilmEntryResponse get(@PathVariable @Min(1) Long id) {
        return filmEntryService.get(id);
    }

    @PutMapping("/{id}")
    public FilmEntryResponse replace(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody FilmEntryReplaceRequest request) {
        return filmEntryService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmEntryResponse patch(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody FilmEntryPatchRequest request) {
        return filmEntryService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Min(1) Long id) {
        filmEntryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

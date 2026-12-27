package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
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
@RequestMapping("/api/v1/filmmaker-profiles")
@Validated
public class FilmmakerProfileController {

    private final FilmmakerProfileService profileService;

    public FilmmakerProfileController(FilmmakerProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    public ResponseEntity<FilmmakerProfileResponse> create(@Valid @RequestBody FilmmakerProfileCreateRequest request) {
        FilmmakerProfileResponse response = profileService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/filmmaker-profiles/" + response.id())).body(response);
    }

    @GetMapping
    public FilmmakerProfilePageResponse list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return FilmmakerProfilePageResponse.from(profileService.list(page, size), response -> response);
    }

    @GetMapping("/search")
    public FilmmakerProfilePageResponse findByTag(
            @RequestParam @NotBlank @Size(max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return FilmmakerProfilePageResponse.from(profileService.findByTag(tag, page, size), response -> response);
    }

    @GetMapping("/{id}")
    public FilmmakerProfileResponse get(@PathVariable @Min(1) Long id) {
        return profileService.get(id);
    }

    @PutMapping("/{id}")
    public FilmmakerProfileResponse replace(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody FilmmakerProfileReplaceRequest request) {
        return profileService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmmakerProfileResponse patch(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody FilmmakerProfilePatchRequest request) {
        return profileService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Min(1) Long id) {
        profileService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record FilmmakerProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String filmmakerName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 5, max = 1000) String bio,
        @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> genreTags) {

    public FilmmakerProfileReplaceRequest {
        filmmakerName = trim(filmmakerName);
        email = trim(email);
        bio = trim(bio);
        genreTags = genreTags == null ? null : genreTags.stream()
                .map(FilmmakerProfileReplaceRequest::trim).toList();
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}

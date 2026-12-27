package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record FilmEntryReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String filmTitle,
        @NotBlank @Size(min = 5, max = 1000) String synopsis,
        @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> genreTags,
        @NotNull @Positive Long ownerId) {

    public FilmEntryReplaceRequest {
        filmTitle = trim(filmTitle);
        synopsis = trim(synopsis);
        genreTags = genreTags == null ? null : genreTags.stream().map(FilmEntryReplaceRequest::trim).toList();
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}

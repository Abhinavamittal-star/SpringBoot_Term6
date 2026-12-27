package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

public record FilmEntryResponse(Long id, String filmTitle, String synopsis, List<String> genreTags, Long ownerId) {
}

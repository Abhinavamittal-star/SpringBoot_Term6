package edu.sst.filmfestivalsubmissionportal.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record FilmmakerProfilePageResponse(
        List<FilmmakerProfileResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {

    public static <T> FilmmakerProfilePageResponse from(Page<T> result, Function<T, FilmmakerProfileResponse> mapper) {
        boolean noMatches = result.getTotalElements() == 0;
        return new FilmmakerProfilePageResponse(result.getContent().stream().map(mapper).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(),
                noMatches || result.isFirst(), noMatches || result.isLast());
    }
}

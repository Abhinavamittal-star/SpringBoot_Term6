package edu.sst.filmfestivalsubmissionportal.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record FilmEntryPageResponse(
        List<FilmEntryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {

    public static <T> FilmEntryPageResponse from(Page<T> result, Function<T, FilmEntryResponse> mapper) {
        boolean noMatches = result.getTotalElements() == 0;
        return new FilmEntryPageResponse(result.getContent().stream().map(mapper).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(),
                noMatches || result.isFirst(), noMatches || result.isLast());
    }
}

package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class FilmEntryPatchRequest {

    @Size(min = 2, max = 100)
    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    private String filmTitle;
    private boolean filmTitleProvided;

    @Size(min = 5, max = 1000)
    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    private String synopsis;
    private boolean synopsisProvided;

    @Size(max = 10)
    private List<@NotBlank @Size(min = 1, max = 40) String> genreTags;
    private boolean genreTagsProvided;

    @Positive
    private Long ownerId;
    private boolean ownerIdProvided;

    public String getFilmTitle() {
        return filmTitle;
    }

    @JsonSetter("filmTitle")
    public void setFilmTitle(String filmTitle) {
        this.filmTitle = trim(filmTitle);
        this.filmTitleProvided = true;
    }

    @JsonIgnore
    public boolean isFilmTitleProvided() {
        return filmTitleProvided;
    }

    public String getSynopsis() {
        return synopsis;
    }

    @JsonSetter("synopsis")
    public void setSynopsis(String synopsis) {
        this.synopsis = trim(synopsis);
        this.synopsisProvided = true;
    }

    @JsonIgnore
    public boolean isSynopsisProvided() {
        return synopsisProvided;
    }

    public List<String> getGenreTags() {
        return genreTags;
    }

    @JsonSetter("genreTags")
    public void setGenreTags(List<String> genreTags) {
        this.genreTags = genreTags == null ? null : genreTags.stream().map(FilmEntryPatchRequest::trim).toList();
        this.genreTagsProvided = true;
    }

    @JsonIgnore
    public boolean isGenreTagsProvided() {
        return genreTagsProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    @JsonSetter("ownerId")
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    @JsonIgnore
    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}

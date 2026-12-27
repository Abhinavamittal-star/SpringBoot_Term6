package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class FilmmakerProfilePatchRequest {

    @Size(min = 2, max = 100)
    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    private String filmmakerName;
    private boolean filmmakerNameProvided;

    @Email
    @Size(max = 254)
    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    private String email;
    private boolean emailProvided;

    @Size(min = 5, max = 1000)
    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    private String bio;
    private boolean bioProvided;

    @Size(max = 10)
    private List<@jakarta.validation.constraints.NotBlank @Size(min = 1, max = 40) String> genreTags;
    private boolean genreTagsProvided;

    public String getFilmmakerName() {
        return filmmakerName;
    }

    @JsonSetter("filmmakerName")
    public void setFilmmakerName(String filmmakerName) {
        this.filmmakerName = trim(filmmakerName);
        this.filmmakerNameProvided = true;
    }

    @JsonIgnore
    public boolean isFilmmakerNameProvided() {
        return filmmakerNameProvided;
    }

    public String getEmail() {
        return email;
    }

    @JsonSetter("email")
    public void setEmail(String email) {
        this.email = trim(email);
        this.emailProvided = true;
    }

    @JsonIgnore
    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getBio() {
        return bio;
    }

    @JsonSetter("bio")
    public void setBio(String bio) {
        this.bio = trim(bio);
        this.bioProvided = true;
    }

    @JsonIgnore
    public boolean isBioProvided() {
        return bioProvided;
    }

    public List<String> getGenreTags() {
        return genreTags;
    }

    @JsonSetter("genreTags")
    public void setGenreTags(List<String> genreTags) {
        this.genreTags = genreTags == null ? null : genreTags.stream()
                .map(FilmmakerProfilePatchRequest::trim).toList();
        this.genreTagsProvided = true;
    }

    @JsonIgnore
    public boolean isGenreTagsProvided() {
        return genreTagsProvided;
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}

package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "filmmaker_profiles")
public class FilmmakerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "filmmaker_name", nullable = false, length = 100)
    private String filmmakerName;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 1000)
    private String bio;

    @ElementCollection
    @CollectionTable(name = "filmmaker_profile_genre_tags", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "tag", nullable = false, length = 40)
    private List<String> genreTags = new ArrayList<>();

    protected FilmmakerProfile() {
    }

    public FilmmakerProfile(String filmmakerName, String email, String bio, List<String> genreTags) {
        this.filmmakerName = filmmakerName;
        this.email = email;
        this.bio = bio;
        this.genreTags = new ArrayList<>(genreTags);
    }

    public Long getId() {
        return id;
    }

    public String getFilmmakerName() {
        return filmmakerName;
    }

    public void setFilmmakerName(String filmmakerName) {
        this.filmmakerName = filmmakerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getGenreTags() {
        return genreTags;
    }

    public void setGenreTags(List<String> genreTags) {
        this.genreTags = new ArrayList<>(genreTags);
    }
}

package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "film_entries")
public class FilmEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "film_title", nullable = false, length = 100)
    private String filmTitle;

    @Column(nullable = false, length = 1000)
    private String synopsis;

    @ElementCollection
    @CollectionTable(name = "film_entry_genre_tags", joinColumns = @JoinColumn(name = "entry_id"))
    @Column(name = "tag", nullable = false, length = 40)
    private List<String> genreTags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private FilmmakerProfile owner;

    protected FilmEntry() {
    }

    public FilmEntry(String filmTitle, String synopsis, List<String> genreTags, FilmmakerProfile owner) {
        this.filmTitle = filmTitle;
        this.synopsis = synopsis;
        this.genreTags = new ArrayList<>(genreTags);
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public String getFilmTitle() {
        return filmTitle;
    }

    public void setFilmTitle(String filmTitle) {
        this.filmTitle = filmTitle;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public List<String> getGenreTags() {
        return genreTags;
    }

    public void setGenreTags(List<String> genreTags) {
        this.genreTags = new ArrayList<>(genreTags);
    }

    public FilmmakerProfile getOwner() {
        return owner;
    }

    public void setOwner(FilmmakerProfile owner) {
        this.owner = owner;
    }
}

package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.FilmEntryNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional
public class FilmEntryService {

    private final FilmEntryRepository filmEntryRepository;
    private final FilmmakerProfileRepository profileRepository;

    public FilmEntryService(FilmEntryRepository filmEntryRepository, FilmmakerProfileRepository profileRepository) {
        this.filmEntryRepository = filmEntryRepository;
        this.profileRepository = profileRepository;
    }

    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        FilmmakerProfile owner = findProfile(request.ownerId());
        FilmEntry entry = new FilmEntry(request.filmTitle(), request.synopsis(), request.genreTags(), owner);
        return toResponse(filmEntryRepository.saveAndFlush(entry));
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse get(Long id) {
        return toResponse(findEntry(id));
    }

    @Transactional(readOnly = true)
    public Page<FilmEntryResponse> list(int page, int size) {
        return filmEntryRepository.findAll(pageRequest(page, size)).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<FilmEntryResponse> findByTag(String tag, int page, int size) {
        return filmEntryRepository.findDistinctByTag(tag.trim(), pageRequest(page, size)).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<FilmEntryResponse> findByOwner(Long ownerId, int page, int size) {
        if (!profileRepository.existsById(ownerId)) {
            throw new FilmmakerProfileNotFoundException(ownerId);
        }
        return filmEntryRepository.findByOwner_Id(ownerId, pageRequest(page, size)).map(this::toResponse);
    }

    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        FilmEntry entry = findEntry(id);
        entry.setFilmTitle(request.filmTitle());
        entry.setSynopsis(request.synopsis());
        entry.setGenreTags(request.genreTags());
        entry.setOwner(findProfile(request.ownerId()));
        return toResponse(filmEntryRepository.saveAndFlush(entry));
    }

    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        if (!request.isFilmTitleProvided() && !request.isSynopsisProvided()
                && !request.isGenreTagsProvided() && !request.isOwnerIdProvided()) {
            throw new InvalidRequestException("PATCH request must include at least one field");
        }
        Map<String, String> nullFields = new LinkedHashMap<>();
        if (request.isFilmTitleProvided() && request.getFilmTitle() == null) {
            nullFields.put("filmTitle", "must not be null");
        }
        if (request.isSynopsisProvided() && request.getSynopsis() == null) {
            nullFields.put("synopsis", "must not be null");
        }
        if (request.isGenreTagsProvided() && request.getGenreTags() == null) {
            nullFields.put("genreTags", "must not be null");
        }
        if (request.isOwnerIdProvided() && request.getOwnerId() == null) {
            nullFields.put("ownerId", "must not be null");
        }
        if (!nullFields.isEmpty()) {
            throw new InvalidRequestException("PATCH fields must not be null", nullFields);
        }

        FilmEntry entry = findEntry(id);
        if (request.isFilmTitleProvided()) {
            entry.setFilmTitle(request.getFilmTitle());
        }
        if (request.isSynopsisProvided()) {
            entry.setSynopsis(request.getSynopsis());
        }
        if (request.isGenreTagsProvided()) {
            entry.setGenreTags(request.getGenreTags());
        }
        if (request.isOwnerIdProvided()) {
            entry.setOwner(findProfile(request.getOwnerId()));
        }
        return toResponse(filmEntryRepository.saveAndFlush(entry));
    }

    public void delete(Long id) {
        filmEntryRepository.delete(findEntry(id));
    }

    private FilmEntry findEntry(Long id) {
        return filmEntryRepository.findById(id).orElseThrow(() -> new FilmEntryNotFoundException(id));
    }

    private FilmmakerProfile findProfile(Long id) {
        return profileRepository.findById(id).orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
    }

    private FilmEntryResponse toResponse(FilmEntry entry) {
        return new FilmEntryResponse(entry.getId(), entry.getFilmTitle(), entry.getSynopsis(),
                List.copyOf(entry.getGenreTags()), entry.getOwner().getId());
    }

    private static PageRequest pageRequest(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}

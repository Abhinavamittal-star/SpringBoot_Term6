package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateFilmmakerProfileEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import edu.sst.filmfestivalsubmissionportal.exception.ResourceConflictException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class FilmmakerProfileService {

    private final FilmmakerProfileRepository profileRepository;
    private final FilmEntryRepository filmEntryRepository;

    public FilmmakerProfileService(
            FilmmakerProfileRepository profileRepository,
            FilmEntryRepository filmEntryRepository) {
        this.profileRepository = profileRepository;
        this.filmEntryRepository = filmEntryRepository;
    }

    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, null);
        FilmmakerProfile profile = new FilmmakerProfile(
                request.filmmakerName(), email, request.bio(), request.genreTags());
        return saveProfile(profile, email);
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse get(Long id) {
        return toResponse(findProfile(id));
    }

    @Transactional(readOnly = true)
    public Page<FilmmakerProfileResponse> list(int page, int size) {
        return profileRepository.findAll(pageRequest(page, size)).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<FilmmakerProfileResponse> findByTag(String tag, int page, int size) {
        return profileRepository.findDistinctByTag(tag.trim(), pageRequest(page, size)).map(this::toResponse);
    }

    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile profile = findProfile(id);
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, id);
        profile.setFilmmakerName(request.filmmakerName());
        profile.setEmail(email);
        profile.setBio(request.bio());
        profile.setGenreTags(request.genreTags());
        return saveProfile(profile, email);
    }

    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        if (!request.isFilmmakerNameProvided() && !request.isEmailProvided()
                && !request.isBioProvided() && !request.isGenreTagsProvided()) {
            throw new InvalidRequestException("PATCH request must include at least one field");
        }
        Map<String, String> nullFields = new LinkedHashMap<>();
        if (request.isFilmmakerNameProvided() && request.getFilmmakerName() == null) {
            nullFields.put("filmmakerName", "must not be null");
        }
        if (request.isEmailProvided() && request.getEmail() == null) {
            nullFields.put("email", "must not be null");
        }
        if (request.isBioProvided() && request.getBio() == null) {
            nullFields.put("bio", "must not be null");
        }
        if (request.isGenreTagsProvided() && request.getGenreTags() == null) {
            nullFields.put("genreTags", "must not be null");
        }
        if (!nullFields.isEmpty()) {
            throw new InvalidRequestException("PATCH fields must not be null", nullFields);
        }

        FilmmakerProfile profile = findProfile(id);
        String email = profile.getEmail();
        if (request.isFilmmakerNameProvided()) {
            profile.setFilmmakerName(request.getFilmmakerName());
        }
        if (request.isEmailProvided()) {
            email = normalizeEmail(request.getEmail());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.isBioProvided()) {
            profile.setBio(request.getBio());
        }
        if (request.isGenreTagsProvided()) {
            profile.setGenreTags(request.getGenreTags());
        }
        return saveProfile(profile, email);
    }

    public void delete(Long id) {
        FilmmakerProfile profile = findProfile(id);
        if (filmEntryRepository.existsByOwner_Id(id)) {
            throw new ResourceConflictException("Filmmaker profile cannot be deleted while it owns film entries");
        }
        profileRepository.delete(profile);
    }

    private FilmmakerProfile findProfile(Long id) {
        return profileRepository.findById(id).orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentProfileId)) {
                throw new DuplicateFilmmakerProfileEmailException(email);
            }
        });
    }

    private FilmmakerProfileResponse saveProfile(FilmmakerProfile profile, String email) {
        try {
            return toResponse(profileRepository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateFilmmakerProfileEmailException(email, exception);
        }
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(profile.getId(), profile.getFilmmakerName(),
                profile.getEmail(), profile.getBio(), List.copyOf(profile.getGenreTags()));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static PageRequest pageRequest(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}

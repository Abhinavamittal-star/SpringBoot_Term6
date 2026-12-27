package edu.sst.filmfestivalsubmissionportal.exception;

public class DuplicateFilmmakerProfileEmailException extends RuntimeException {

    public DuplicateFilmmakerProfileEmailException(String email) {
        super("Contact email already belongs to another filmmaker profile: " + email);
    }

    public DuplicateFilmmakerProfileEmailException(String email, Throwable cause) {
        super("Contact email already belongs to another filmmaker profile: " + email, cause);
    }
}

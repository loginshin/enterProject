package com.enterProject.enterProject.auth.domain.exception;

public class DuplicateEmailException extends RuntimeException {

    private final String email;

    private DuplicateEmailException(String email) {
        super("EMAIL_ALREADY_EXISTS");
        this.email = email;
    }

    public static DuplicateEmailException forEmail(String email) {
        return new DuplicateEmailException(email);
    }

    public String getEmail() {
        return email;
    }
}

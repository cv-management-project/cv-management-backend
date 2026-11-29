package com.aa2.cv_management.exception;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("A person with email " + email + " already exists.");
    }
}

package com.aa2.cv_management.exception;

public class DuplicateActivityException extends RuntimeException {

    public static final String MESSAGE = "This activity already exists in this CV.";

    public DuplicateActivityException() {
        super(MESSAGE);
    }
}

package com.aa2.cv_management.exception;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException() {
        super("Your account no longer exists. Please log in again.");
    }
}

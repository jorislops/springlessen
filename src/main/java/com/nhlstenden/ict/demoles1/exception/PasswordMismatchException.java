package com.nhlstenden.ict.demoles1.exception;

public class PasswordMismatchException extends RuntimeException {

    public PasswordMismatchException() {
        super("Password confirmation must match password");
    }
}

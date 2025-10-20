package com.github.Ignacio.my_Library_In_Spring.HandingError;

public class UnauthorizedUserException extends RuntimeException {
    public UnauthorizedUserException(String message) {
        super(message);
    }
}

package com.github.Ignacio.my_Library_In_Spring.HandingError;

public class NotFoundUserException extends RuntimeException {
    public NotFoundUserException(String message) {
        super(message);
    }
}

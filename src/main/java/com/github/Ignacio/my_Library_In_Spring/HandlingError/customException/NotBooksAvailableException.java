package com.github.Ignacio.my_Library_In_Spring.HandlingError.customException;

public class NotBooksAvailableException extends RuntimeException {
    public NotBooksAvailableException(String message) {
        super(message);
    }
}

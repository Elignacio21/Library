package com.github.Ignacio.my_Library_In_Spring.HandlingError.customException;

public class NotAuthorAvailableException extends RuntimeException {
    public NotAuthorAvailableException(String message) {
        super(message);
    }
}

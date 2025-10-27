package com.github.Ignacio.my_Library_In_Spring.HandlingError.customException;

public class UnauthorizedUserException extends RuntimeException {
    public UnauthorizedUserException(String message) {
        super(message);
    }
}

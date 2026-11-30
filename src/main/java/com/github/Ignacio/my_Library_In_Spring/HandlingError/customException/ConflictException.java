package com.github.Ignacio.my_Library_In_Spring.HandlingError.customException;


public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}

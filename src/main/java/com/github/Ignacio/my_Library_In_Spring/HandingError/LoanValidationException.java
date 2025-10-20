package com.github.Ignacio.my_Library_In_Spring.HandingError;

public class LoanValidationException extends RuntimeException {
    public LoanValidationException(String message) {
        super(message);
    }
}

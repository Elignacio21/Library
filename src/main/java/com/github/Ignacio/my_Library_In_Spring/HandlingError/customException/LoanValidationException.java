package com.github.Ignacio.my_Library_In_Spring.HandlingError.customException;

public class LoanValidationException extends RuntimeException {
    public LoanValidationException(String message) {
        super(message);
    }
}

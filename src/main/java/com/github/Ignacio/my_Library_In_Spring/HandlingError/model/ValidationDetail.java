package com.github.Ignacio.my_Library_In_Spring.HandlingError.model;

/**
 *class that represent error of validation in field that use jakarta.validation.constraints
 */
public record ValidationDetail(String field,String errorCode,String message) {

}

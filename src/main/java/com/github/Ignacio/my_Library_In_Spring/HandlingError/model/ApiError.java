package com.github.Ignacio.my_Library_In_Spring.HandlingError.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * class that represent a model for exception object
 */
@Getter
@Setter
@Builder
public class ApiError {
    @Positive
    private int code;

    @NotBlank
    private String type;

    @NotBlank
    private String message;

    @NotBlank
    private String path;

    private LocalDateTime time;

    private List<ValidationDetail> details;

}

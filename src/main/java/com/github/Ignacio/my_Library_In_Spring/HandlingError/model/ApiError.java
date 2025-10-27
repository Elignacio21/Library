package com.github.Ignacio.my_Library_In_Spring.HandlingError.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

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

    public ApiError(int code, String type, String message, String path, LocalDateTime time, List<ValidationDetail> details) {
        this.code = code;
        this.type = type;
        this.message = message;
        this.path = path;
        this.time = time;
        this.details = details;
    }

    public ApiError(int code, String type, String message, String path, LocalDateTime time) {
        this.code = code;
        this.type = type;
        this.message = message;
        this.path = path;
        this.time = time;
    }
}

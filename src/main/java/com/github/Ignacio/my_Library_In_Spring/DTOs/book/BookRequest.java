package com.github.Ignacio.my_Library_In_Spring.DTOs.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for book requests.
 */
@Getter
@Setter
@Builder
public class BookRequest {

    @NotBlank
    private String title;

    @NotNull(message = "Author ID must not be null")
    @Positive(message = "Author ID must be a positive number")
    private Long authorId;

    @NotBlank
    private String gender;

    @NotNull(message = "Year of publication must not be null")
    @Positive(message = "Year of publication must be a positive number")
    private Integer yearOfPublication;

    @NotBlank
    private String editorial;
}

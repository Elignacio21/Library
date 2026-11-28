package com.github.Ignacio.my_Library_In_Spring.DTOs.book;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Base DTO for book information.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class  BookBaseDTO {
    @NotBlank
    private String title;

    @NotNull(message = "Author ID must not be null")
    @Positive(message = "Author ID must be a positive number")
    private Long authorId;

    @NotNull
    private Genre gender;

    @NotNull(message = "Year of publication must not be null")
    @Positive(message = "Year of publication must be a positive number")
    private Integer yearOfPublication;

    @NotBlank
    private String editorial;
}

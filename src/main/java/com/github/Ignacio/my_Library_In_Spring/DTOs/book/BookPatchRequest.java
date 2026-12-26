package com.github.Ignacio.my_Library_In_Spring.DTOs.book;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for optional book update fields.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "title not valid")
    private String title;

    @Positive(message = "authorId must be positive")
    private Long authorId;

    private Genre gender;

    @Positive(message = "yearOfPublication must be positive")
    private Integer yearOfPublication;

    @Pattern(regexp = ".*\\S.*", message = "editorial not valid")
    private String editorial;
}
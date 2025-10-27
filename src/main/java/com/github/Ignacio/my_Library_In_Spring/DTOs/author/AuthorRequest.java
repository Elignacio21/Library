package com.github.Ignacio.my_Library_In_Spring.DTOs.author;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for author requests.
 */
@Getter
@Setter
@Builder
public class AuthorRequest {

    @Positive(message = "id not valid")
    private Long id;

    @NotBlank(message = "name not valid")
    private String name;

    @NotBlank(message = "nationality not valid")
    private String nationality;

    @NotBlank(message = "biography not valid")
    private String biography;

    public AuthorRequest(String name, String nationality, String biography) {
        this.name = name;
        this.nationality = nationality;
        this.biography = biography;
    }
}

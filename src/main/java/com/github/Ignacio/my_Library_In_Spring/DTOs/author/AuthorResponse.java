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
public class  AuthorResponse {

    @Positive(message = "id not valid")
    private Long id;

    @NotBlank(message = "name not valid")
    private String name;

    @NotBlank(message = "nationality not valid")
    private String nationality;

    @NotBlank(message = "biography not valid")
    private String biography;
}

package com.github.Ignacio.my_Library_In_Spring.DTOs.author;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for optional author update fields.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "name not valid")
    private String name;

    @Pattern(regexp = ".*\\S.*", message = "nationality not valid")
    private String nationality;

    @Pattern(regexp = ".*\\S.*", message = "biography not valid")
    private String biography;
}
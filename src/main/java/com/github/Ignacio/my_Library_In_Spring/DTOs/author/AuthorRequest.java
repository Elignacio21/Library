package com.github.Ignacio.my_Library_In_Spring.DTOs.author;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * DTO for author requests.
 */
@Getter
@Setter
@SuperBuilder
public class AuthorRequest  extends AuthorBaseDTO{

}

package com.github.Ignacio.my_Library_In_Spring.DTOs.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * DTO for book requests.
 */
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class BookRequest extends BookBaseDTO{

}

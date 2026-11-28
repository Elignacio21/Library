package com.github.Ignacio.my_Library_In_Spring.DTOs.book;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * DTO for creating a new book.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class BookCreateRequest extends BookBaseDTO {

    @Positive
    @NotNull
    private Integer stock;

}

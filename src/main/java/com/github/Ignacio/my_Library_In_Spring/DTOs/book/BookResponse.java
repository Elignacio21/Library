package com.github.Ignacio.my_Library_In_Spring.DTOs.book;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for book responses.
 */
@Getter
@Setter
@Builder
public class BookResponse {
    private Long id ;
    private String title;
    private String authorName;
    private Long authorId;
    private String gender;
    private Integer availableCopies;
    private Integer totalCopies;
    private boolean available;

    public BookResponse(){}

}

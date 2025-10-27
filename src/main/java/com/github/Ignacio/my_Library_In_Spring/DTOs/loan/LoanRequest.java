package com.github.Ignacio.my_Library_In_Spring.DTOs.loan;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for loan requests.
 */
@Getter
@Setter
public class LoanRequest {

    @NotNull(message = "User ID must not be null")
    @Positive(message = "User ID must be a positive number")
    private Long idUser;

    @NotNull(message = "Book ID must not be null")
    @Positive(message = "Book ID must be a positive number")
    private Long bookId;

    @NotNull(message = "Stock must not be null")
    @Positive(message = "Stock must be a positive number")
    private Integer stock;

    public LoanRequest(Long bookId, Long idUser, Integer stock) {
        this.bookId = bookId;
        this.idUser = idUser;
        this.stock = stock;
    }
}

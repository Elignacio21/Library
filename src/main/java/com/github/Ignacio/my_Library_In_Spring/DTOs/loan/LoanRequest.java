package com.github.Ignacio.my_Library_In_Spring.DTOs.loan;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for loan requests.
 */
@Getter
@Setter
@NoArgsConstructor
public class LoanRequest {

    @NotNull(message = "Book ID must not be null")
    @Positive(message = "Book ID must be a positive number")
    private Long bookId;

    @NotNull(message = "Stock must not be null")
    @Positive(message = "Stock must be a positive number")
    private Integer stock;

    public LoanRequest(Long bookId, Integer stock) {
        this.bookId = bookId;
        this.stock = stock;
    }
}

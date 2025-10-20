package com.github.Ignacio.my_Library_In_Spring.DTOs;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class LoanItemRequest {
        @NotNull
        @Positive
        private Long bookId;

        @NotNull
        @Positive
        private Integer stock;

    public LoanItemRequest(Long bookId, Integer stock) {
        this.bookId = bookId;
        this.stock = stock;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}

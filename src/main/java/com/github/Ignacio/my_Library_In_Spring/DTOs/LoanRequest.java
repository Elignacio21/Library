package com.github.Ignacio.my_Library_In_Spring.DTOs;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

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

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Long getIdUser() {
        return idUser;
    }

    public void setIdUser(Long idUser) {
        this.idUser = idUser;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}

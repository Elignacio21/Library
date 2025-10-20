package com.github.Ignacio.my_Library_In_Spring.DTOs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public class MultipleLoanRequest {
        @NotNull(message = "User ID must not be null")
        @Positive(message = "User ID must be a positive number")
        private Long idUser;

        @Valid
        @NotEmpty
        private List<LoanItemRequest> bookIds;

    public MultipleLoanRequest(Long idUser, List<LoanItemRequest> bookIds) {
        this.idUser = idUser;
        this.bookIds = bookIds;
    }

    public Long getIdUser() {
        return idUser;
    }

    public void setIdUser(Long idUser) {
        this.idUser = idUser;
    }

    public List<LoanItemRequest> getBookIds() {
        return bookIds;
    }

    public void setBookIds(List<LoanItemRequest> bookIds) {
        this.bookIds = bookIds;
    }
}

package com.github.Ignacio.my_Library_In_Spring.DTOs;

import java.time.LocalDateTime;



public class LoanResponse {
    private Long id;
    private Integer stock;

    private SimplyBook book;
    private SimplyUser user;

    private LocalDateTime loanDate;
    private LocalDateTime returnDate;
    private boolean returned;


    public LoanResponse(Long id, Integer stock, SimplyBook book, SimplyUser user, LocalDateTime loanDate, LocalDateTime returnDate, boolean returned) {
        this.id = id;
        this.stock = stock;
        this.book = book;
        this.user = user;
        this.loanDate = loanDate;
        this.returnDate = returnDate;
        this.returned = returned;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public SimplyBook getBook() {
        return book;
    }

    public void setBook(SimplyBook book) {
        this.book = book;
    }

    public SimplyUser getUser() {
        return user;
    }

    public void setUser(SimplyUser user) {
        this.user = user;
    }

    public LocalDateTime getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDateTime loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isReturned() {
        return returned;
    }

    public void setReturned(boolean returned) {
        this.returned = returned;
    }
}



package com.github.Ignacio.my_Library_In_Spring.DTOs;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class LoanResponse {
    private Long id;
    private Integer stock;

    private SimplyBook book;
    private SimplyUser user;

    private LocalDateTime loanDate;
    private LocalDateTime returnDate;
    private boolean returned;


}



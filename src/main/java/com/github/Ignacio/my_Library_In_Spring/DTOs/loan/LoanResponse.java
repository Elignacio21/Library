package com.github.Ignacio.my_Library_In_Spring.DTOs.loan;

import com.github.Ignacio.my_Library_In_Spring.DTOs.user.SimplyUser;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.SimplyBook;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * DTO for loan responses.
 */
@Getter
@Setter
@Builder
public class LoanResponse {
    private Long id;
    private Integer stock;

    private SimplyBook book;
    private SimplyUser user;

    private LocalDateTime loanDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnedAt;
    private boolean returned;


}



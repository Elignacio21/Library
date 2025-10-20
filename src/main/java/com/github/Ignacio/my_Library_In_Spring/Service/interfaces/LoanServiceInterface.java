package com.github.Ignacio.my_Library_In_Spring.Service.interfaces;

import com.github.Ignacio.my_Library_In_Spring.DTOs.LoanRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.LoanResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.MultipleLoanRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface LoanServiceInterface {
    LoanResponse createLoan(LoanRequest request) throws IllegalAccessException;

    List<LoanResponse> createMultipleLoans(MultipleLoanRequest request);

    LoanResponse getLoanById(Long id);

    LoanResponse returnLoan(Long id);

    boolean isPenalizedUser(Long userId);

    void applyPenalty(Long userId, LocalDateTime expectedReturnDate);

    List<LoanResponse> getLoansByUserId(Long userId);
}

package com.github.Ignacio.my_Library_In_Spring.Service.interfaces;

import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.MultipleLoanRequest;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface for Loan Service defining loan-related operations.
 */
public interface LoanServiceInterface {
    LoanResponse createLoan(LoanRequest request, String requesterEmail) throws IllegalAccessException;

    List<LoanResponse> createMultipleLoans(MultipleLoanRequest request, String requesterEmail);

    LoanResponse getLoanById(Long id);

    LoanResponse returnLoan(Long id);

    boolean isPenalizedUser(Long userId);

    void applyPenalty(Long userId, LocalDateTime expectedReturnDate);

    List<LoanResponse> getLoansByUserId(Long userId);
}

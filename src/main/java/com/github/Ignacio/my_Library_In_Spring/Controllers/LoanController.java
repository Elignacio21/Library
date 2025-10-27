package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.MultipleLoanRequest;
import com.github.Ignacio.my_Library_In_Spring.Service.LoanService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {
    private static final Logger logger = LoggerFactory.getLogger(LoanController.class);

    @Autowired
    private LoanService service;

    @PostMapping
    public ResponseEntity<?> post(@RequestBody @Valid LoanRequest request) throws IllegalAccessException {
        logger.info("Creating new loan for user ID: {} and book ID: {}",
                request.getIdUser(), request.getBookId());
        LoanResponse result = service.createLoan(request);
        logger.info("Loan created successfully - Loan ID: {}, Book ID: {}, User ID: {}",
                result.getId(), result.getBook().id(), result.getUser().id());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/multipleLoan")
    public ResponseEntity<List<LoanResponse>> multipleLoan(@RequestBody @Valid
                                                               MultipleLoanRequest request) {
        logger.info("Creating multiple loans for user ID: {} with {} books",
                request.getIdUser(), request.getBookIds().size());

        List<LoanResponse> result = service.createMultipleLoans(request);

        logger.info("Created {} loans successfully for user ID: {}",
                result.size(), request.getIdUser());
        logger.debug("Loan IDs created: {}", result.stream().map(LoanResponse::getId).toList());

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<LoanResponse> returnLoan(@PathVariable Long id) {
        logger.info("Returning loan with ID: {}", id);

        LoanResponse result = service.returnLoan(id);

        logger.info("Loan ID: {} marked as returned successfully", id);
        logger.debug("Return date for loan ID {}: {}",
                id, result.getReturnDate());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        logger.info("Fetching loan details for ID: {}", id);

        LoanResponse result = service.getLoanById(id);

        logger.debug("Loan found - Book ID: {}, User ID: {}",
                result.getBook().id(), result.getUser().id());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/getLoansByUserId/{id}")
    public ResponseEntity<List<LoanResponse>> getLoansByUserId(@PathVariable Long id) {
        logger.info("Fetching all loans for user ID: {}", id);

        List<LoanResponse> list = service.getLoansByUserId(id);

        if (list.isEmpty()) {
            logger.warn("No loans found for user ID: {}", id);
            return ResponseEntity.noContent().build();
        }

        logger.info("Found {} loans for user ID: {}", list.size(), id);
        logger.debug("Loan IDs for user ID {}: {}", id, list.stream()
                .map(LoanResponse::getId).toList());

        return ResponseEntity.ok(list);
    }
}

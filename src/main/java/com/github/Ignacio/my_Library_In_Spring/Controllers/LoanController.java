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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * Controller responsible for handling loan-related requests.
 */
@RestController
@RequestMapping("/loans")
public class LoanController {
    private static final Logger logger = LoggerFactory.getLogger(LoanController.class);

    @Autowired
    private LoanService service;

    /**
     * Creates a new loan.
     *
     * @param request the loan request containing book ID and stock
     * @return ResponseEntity containing the created loan details
     * @throws IllegalAccessException if the loan cannot be created
     */
    @PostMapping
    public ResponseEntity<?> post(@RequestBody @Valid LoanRequest request,
                                  Authentication authentication) throws IllegalAccessException {
        logger.info("Creating new loan for authenticated user: {} and book ID: {}",
                authentication.getName(), request.getBookId());
        LoanResponse result = service.createLoan(request, authentication.getName());
        logger.info("Loan created successfully - Loan ID: {}, Book ID: {}, User ID: {}",
                result.getId(), result.getBook().id(), result.getUser().id());
        return ResponseEntity.ok(result);
    }

    /**
     * Creates multiple loans for a user.
     *
     * @param request the multiple loan request containing a list of book items
     * @return ResponseEntity containing the list of created loan details
     */
    @PostMapping("/multipleLoan")
    public ResponseEntity<List<LoanResponse>> multipleLoan(@RequestBody @Valid
                                                               MultipleLoanRequest request,
                                                           Authentication authentication) {
        logger.info("Creating multiple loans for authenticated user: {} with {} books",
                authentication.getName(), request.getBookIds().size());

        List<LoanResponse> result = service.createMultipleLoans(request, authentication.getName());

        logger.info("Created {} loans successfully for authenticated user: {}",
                result.size(), authentication.getName());
        logger.debug("Loan IDs created: {}", result.stream().map(LoanResponse::getId).toList());

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    /**
     * Marks a loan as returned.
     *
     * @param id the ID of the loan to be returned
     * @return ResponseEntity containing the updated loan details
     */
    @PatchMapping("/{id}")
    public ResponseEntity<LoanResponse> returnLoan(@PathVariable Long id, Authentication authentication) {
        logger.info("Returning loan with ID: {}", id);

        LoanResponse result = service.returnLoan(id, authentication.getName(), isAdmin(authentication));

        logger.info("Loan ID: {} marked as returned successfully", id);
        logger.debug("Return date for loan ID {}: {}",
                id, result.getReturnDate());

        return ResponseEntity.ok(result);
    }

    @PatchMapping("/returnMultipleLoans")
    public ResponseEntity<List<LoanResponse>> returnMultipleLoans(@RequestBody List<Long> loanIds,
                                                                   Authentication authentication) {
        logger.info("Returning multiple loans with IDs: {}", loanIds);
        boolean admin = isAdmin(authentication);
        List<LoanResponse> result = service.returnMultipleLoans(loanIds, authentication.getName(), admin);
        logger.info("Successfully returned {} loans", result.size());
        logger.debug("Returned loan IDs: {}", result.stream().map(LoanResponse::getId).toList());
        return ResponseEntity.ok(result);
    }

    /**
     * Retrieves loan details by ID.
     *
     * @param id the ID of the loan
     * @return ResponseEntity containing the loan details
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id, Authentication authentication) {
        logger.info("Fetching loan details for ID: {}", id);

        LoanResponse result = service.getLoanById(id, authentication.getName(), isAdmin(authentication));

        logger.debug("Loan found - Book ID: {}, User ID: {}",
                result.getBook().id(), result.getUser().id());
        return ResponseEntity.ok(result);
    }

    /**
     * Retrieves all loans for a specific user by user ID.
     *
     * @param id the ID of the user
     * @return ResponseEntity containing the list of loans for the user
     */
    @GetMapping("/getLoansByUserId/{id}")
    public ResponseEntity<List<LoanResponse>> getLoansByUserId(@PathVariable Long id,
                                                               Authentication authentication) {
        logger.info("Fetching all loans for user ID: {}", id);

        List<LoanResponse> list = service.getLoansByUserId(id, authentication.getName(),
                isAdmin(authentication));

        if (list.isEmpty()) {
            logger.warn("No loans found for user ID: {}", id);
            return ResponseEntity.noContent().build();
        }

        logger.info("Found {} loans for user ID: {}", list.size(), id);
        logger.debug("Loan IDs for user ID {}: {}", id, list.stream()
                .map(LoanResponse::getId).toList());

        return ResponseEntity.ok(list);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

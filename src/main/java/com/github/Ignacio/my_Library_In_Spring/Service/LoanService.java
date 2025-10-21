package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.*;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandingError.*;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import com.github.Ignacio.my_Library_In_Spring.Service.interfaces.LoanServiceInterface;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanService implements LoanServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(LoanService.class);
    @Autowired
    private Mapper mapper;

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryLoan repositoryLoan;

    @Autowired
    private RepositoryBook repositoryBook;

    @Override
    @Transactional
    public LoanResponse createLoan(LoanRequest request) {
        logger.info("Attempting to create loan for user ID {} and book ID {}",
                request.getIdUser(), request.getIdUser());

        Loan loan = mapper.toLoanEntity(request);
        isValidLoan(request);
        Book book = loan.getBook();

        book.setAvailableCopies(book.getAvailableCopies() - request.getStock());
        loan.setReturnDate(LocalDateTime.now().plusDays(10));

        repositoryBook.save(book);
        repositoryLoan.save(loan);

        logger.info("Loan created successfully for book '{}' (ID {})",
                book.getTitle(), book.getId());

        return mapper.toLoanResponse(loan);
    }

    private void isValidLoan(LoanRequest request) {
        logger.debug("Validating loan request for user ID {} and book ID {}",
                request.getIdUser(), request.getIdUser());

        Loan loan = mapper.toLoanEntity(request);
        Book book = loan.getBook();

        if (request.getStock() <= 0) {
            logger.warn("Invalid loan request: requested stock <= 0");
            throw new LoanValidationException("you must request 1 or more books");
        }

        if (isPenalizedUser(request.getIdUser())) {
            logger.warn("Unauthorized loan attempt: user ID {} is penalized", request.getIdUser());
            throw new UnauthorizedUserException("Unauthorized user: account is penalized.");
        }

        if (book.getAvailableCopies() == 0) {
            logger.warn("Book ID {} is out of stock", book.getId());
            throw new NotBooksAvailableException("stock not available of book with id: " + book.getId());
        }

        if (request.getStock() > book.getAvailableCopies()) {
            logger.warn("User ID {} requested {} copies but only {} available for book ID {}",
                    request.getIdUser(), request.getStock(), book.getAvailableCopies(), book.getId());
            throw new LoanValidationException("The number of books requested exceeds the number available");
        }

        logger.debug("Loan request validation successful for user ID {} and book ID {}",
                request.getIdUser(), request.getBookId());
    }

    @Override
    @Transactional
    public List<LoanResponse> createMultipleLoans(MultipleLoanRequest request) {
        logger.info("Creating multiple loans for user ID {}", request.getIdUser());

        if (isPenalizedUser(request.getIdUser())) {
            logger.warn("Unauthorized multiple loan attempt: user ID {} is penalized",
                    request.getIdUser());
            throw new UnauthorizedUserException("Unauthorized user: account is penalized.");
        }

        List<LoanResponse> result = new ArrayList<>();

        for (LoanItemRequest item : request.getBookIds()) {
            logger.debug("Processing loan for book ID {}", item.getBookId());

            LoanRequest singleLoanRequest = new LoanRequest(
                    item.getBookId(),
                    request.getIdUser(),
                    item.getStock());

            LoanResponse response = createLoan(singleLoanRequest);
            result.add(response);
        }

        logger.info("All loans created successfully for user ID {}", request.getIdUser());
        return result;
    }

    @Override
    public LoanResponse getLoanById(Long id) {
        logger.info("Fetching loan by ID {}", id);

        Loan loan = repositoryLoan.findById(id)
                .orElseThrow(() -> {
                    logger.error("Loan with ID {} not found", id);
                    return new NotFoundException("Loan with id: " + id + " not found");
                });

        return mapper.toLoanResponse(loan);
    }

    @Override
    @Transactional
    public LoanResponse returnLoan(Long id) {
        logger.info("Attempting to return loan with ID {}", id);

        Loan loan = repositoryLoan.findById(id).orElseThrow(() -> {
            logger.error("Loan with ID {} not found for return", id);
            return new NotFoundException("Loan with id: " + id + " not found");
        });

        if (loan.getReturned()) {
            logger.warn("Loan with ID {} already returned", id);
            throw new LoanValidationException("book already returned");
        }

        Book book = loan.getBook();
        loan.setReturned(true);
        book.setAvailableCopies(book.getAvailableCopies() + loan.getStock());

        repositoryBook.save(book);
        repositoryLoan.save(loan);

        logger.info("Loan with ID {} successfully returned", id);
        return mapper.toLoanResponse(loan);
    }

    @Override
    public boolean isPenalizedUser(Long userId) {
        logger.debug("Checking if user ID {} is penalized", userId);

        User user = repositoryUser.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User with ID {} not found", userId);
                    return new NotFoundException("User not found with id:" + userId);
                });

        return user.isPenalized();
    }

    @Override
    @Transactional
    public void applyPenalty(Long userId, LocalDateTime expectedReturnDate) {
        logger.info("Applying penalty to user ID {} until {}", userId, expectedReturnDate);

        User user = repositoryUser.findById(userId).orElseThrow(() -> {
            logger.error("User with ID {} not found for penalty application", userId);
            return new NotFoundException("User not found with id:" + userId);
        });

        user.setPenalized(true);
        user.setPenalityDate(expectedReturnDate);
        repositoryUser.save(user);

        logger.info("Penalty applied successfully to user ID {}", userId);
    }

    @Override
    public List<LoanResponse> getLoansByUserId(Long userId) {
        logger.info("Fetching all loans for user ID {}", userId);

        return repositoryLoan.findLoansByUserId(userId)
                .stream()
                .map(item -> mapper.toLoanResponse(item))
                .toList();
    }
}

package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.*;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanItemRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.MultipleLoanRequest;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.LoanValidationException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotBooksAvailableException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.UnauthorizedUserException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import com.github.Ignacio.my_Library_In_Spring.Service.interfaces.LoanServiceInterface;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
/**
 *  Service class for managing loans.
 */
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


    /**
     * Creates a new loan based on the provided LoanRequest.
     *
     * @param request the LoanRequest containing user ID, book ID, and stock
     * @return LoanResponse representing the created loan
     * @throws LoanValidationException if the loan request is invalid
     * @throws UnauthorizedUserException if the user is penalized
     * @throws NotBooksAvailableException if there are not enough available copies of the book
     */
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

    @Transactional
    public LoanResponse createLoan(LoanRequest request, String requesterEmail) {
        User requester = findRequester(requesterEmail);
        request.setIdUser(requester.getId());
        return createLoan(request);
    }

    /**
     * Validates the loan request to ensure it meets all necessary criteria.
     *
     * @param request the LoanRequest to validate
     * @throws LoanValidationException if the loan request is invalid
     * @throws UnauthorizedUserException if the user is penalized
     * @throws NotBooksAvailableException if there are not enough available copies of the book
     */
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
            throw new LoanValidationException("stock not available of book with id: " + book.getId());
        }

        if (request.getStock() > book.getAvailableCopies()) {
            logger.warn("User ID {} requested {} copies but only {} available for book ID {}",
                    request.getIdUser(), request.getStock(), book.getAvailableCopies(), book.getId());
            throw new LoanValidationException("The number of books requested exceeds the number available");
        }

        logger.debug("Loan request validation successful for user ID {} and book ID {}",
                request.getIdUser(), request.getBookId());
    }

    /**
     * Creates multiple loans based on the provided MultipleLoanRequest.
     *
     * @param request the MultipleLoanRequest containing user ID and list of book items
     * @return List of LoanResponse representing the created loans
     * @throws UnauthorizedUserException if the user is penalized
     */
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
            isValidLoan(singleLoanRequest);
            LoanResponse response = createLoan(singleLoanRequest);
            result.add(response);
        }

        logger.info("All loans created successfully for user ID {}", request.getIdUser());
        return result;
    }

    @Transactional
    public List<LoanResponse> createMultipleLoans(MultipleLoanRequest request, String requesterEmail) {
        User requester = findRequester(requesterEmail);
        request.setIdUser(requester.getId());
        return createMultipleLoans(request);
    }

    /**
     * Processes the return of multiple loans based on the provided list of loan IDs.
     *
     * @param loanIds the list of loan IDs to return
     * @return List of LoanResponse representing the returned loans
     */
    @Transactional
    public List<LoanResponse> returnMultipleLoans(List<Long> loanIds){
        List<LoanResponse> response = new ArrayList<>();
        for(Long id : loanIds){
            LoanResponse returned = returnLoan(id);
            response.add(returned);
        }
        return response;
    }

    @Transactional
    public List<LoanResponse> returnMultipleLoans(List<Long> loanIds,
                                                  String requesterEmail,
                                                  boolean admin) {
        if (!admin) {
            for (Long id : loanIds) {
                Loan loan = repositoryLoan.findById(id)
                        .orElseThrow(() -> new NotFoundException("Loan with id: " + id + " not found"));
                assertOwner(loan, requesterEmail, false);
            }
        }
        return returnMultipleLoans(loanIds);
    }

    /**
     * Retrieves a loan by its ID.
     *
     * @param id the ID of the loan to retrieve
     * @return LoanResponse representing the retrieved loan
     * @throws NotFoundException if the loan with the specified ID is not found
     */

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

    public LoanResponse getLoanById(Long id, String requesterEmail, boolean admin) {
        Loan loan = repositoryLoan.findById(id)
                .orElseThrow(() -> new NotFoundException("Loan with id: " + id + " not found"));
        assertOwner(loan, requesterEmail, admin);
        return mapper.toLoanResponse(loan);
    }

    /**
     * Processes the return of a loan by its ID.
     *
     * @param id the ID of the loan to return
     * @return LoanResponse representing the returned loan
     * @throws NotFoundException if the loan with the specified ID is not found
     * @throws LoanValidationException if the loan has already been returned
     */
    @Override
    @Transactional
    public LoanResponse returnLoan(Long id) {
        logger.info("Attempting to return loan with ID {}", id);
        Loan loan = repositoryLoan.findById(id).orElseThrow(() -> {
            logger.error("Loan with ID {} not found for return", id);
            return new NotFoundException("Loan with id: " + id + " not found");
        });

        if (loan.isReturned()) {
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

    @Transactional
    public LoanResponse returnLoan(Long id, String requesterEmail, boolean admin) {
        Loan loan = repositoryLoan.findById(id)
                .orElseThrow(() -> new NotFoundException("Loan with id: " + id + " not found"));
        assertOwner(loan, requesterEmail, admin);
        return returnLoan(id);
    }

    /**
     * Checks if a user is penalized based on their user ID.
     *
     * @param userId the ID of the user to check
     * @return true if the user is penalized, false otherwise
     * @throws NotFoundException if the user with the specified ID is not found
     */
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

    /**
     * Applies a penalty to a user if they fail to meet the specified expected return date.
     *
     * @param userId the ID of the user to penalize
     * @param expectedReturnDate the date until which the user is penalized
     * @throws NotFoundException if the user with the specified ID is not found
     */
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

    /**
     * Retrieves all loans associated with a specific user ID.
     *
     * @param userId the ID of the user whose loans are to be retrieved
     * @return List of LoanResponse representing the user's loans
     */
    @Override
    public List<LoanResponse> getLoansByUserId(Long userId) {
        logger.info("Fetching all loans for user ID {}", userId);

        return repositoryLoan.findLoansByUserId(userId)
                .stream()
                .map(item -> mapper.toLoanResponse(item))
                .toList();
    }

    public List<LoanResponse> getLoansByUserId(Long userId, String requesterEmail, boolean admin) {
        if (!admin) {
            User requester = findRequester(requesterEmail);
            if (!requester.getId().equals(userId)) {
                throw new UnauthorizedUserException("You can only access your own loans");
            }
        }
        return getLoansByUserId(userId);
    }

    private User findRequester(String email) {
        return repositoryUser.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user no longer exists"));
    }

    private void assertOwner(Loan loan, String requesterEmail, boolean admin) {
        if (!admin && !loan.getUser().getEmail().equals(requesterEmail)) {
            throw new UnauthorizedUserException("You can only access your own loans");
        }
    }
}

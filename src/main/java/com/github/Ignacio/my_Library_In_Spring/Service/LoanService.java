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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanService implements LoanServiceInterface {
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
        Loan loan = mapper.toLoanEntity(request);
        isValidLoan(request);
        Book book = loan.getBook();

        book.setAvailableCopies(book.getAvailableCopies()-request.getStock());
        loan.setReturnDate(LocalDateTime.now().plusDays(10));

        repositoryBook.save(book);
        repositoryLoan.save(loan);
        return mapper.toLoanResponse(loan);
    }

    private void isValidLoan(LoanRequest request){
        Loan loan = mapper.toLoanEntity(request);
        Book book = loan.getBook();
        if(request.getStock() <= 0){
            throw  new LoanValidationException("you must request 1 o more books");
        }

        if(isPenalizedUser(request.getIdUser())){
            throw new UnauthorizedUserException("Unauthorized user: account is penalized.");
        }
        if(book.getAvailableCopies() == 0){
            throw  new NotBooksAvailableException("stock not available of book with id: "+book.getId());
        }

        if (request.getStock() > book.getAvailableCopies()) {
            throw new LoanValidationException("The number of books requested exceeds the number available");
        }
    }

    @Override
    @Transactional
    public List<LoanResponse> createMultipleLoans(MultipleLoanRequest request){
        if(isPenalizedUser(request.getIdUser())){
            throw new UnauthorizedUserException("Unauthorized user: account is penalized.");
        }

        List<LoanResponse> result = new ArrayList<>();

        for(LoanItemRequest item : request.getBookIds()){
            LoanRequest singleLoanRequest = new LoanRequest(
                    item.getBookId()
                    ,request.getIdUser()
                    ,item.getStock());

            LoanResponse response = createLoan(singleLoanRequest);
            result.add(response);
        }
        return result;
    }

    @Override
    public LoanResponse getLoanById(Long id) {
        Loan loan = repositoryLoan.findById(id)
                .orElseThrow(
                        () -> new NotFoundException("Loan with id: "+ id+" not found"));
        return mapper.toLoanResponse(loan);
    }

    @Override
    @Transactional
    public LoanResponse returnLoan(Long id) {
        Loan loan = repositoryLoan.findById(id).orElseThrow(
                () -> new NotFoundException("Loan with id: "+id+" not found"));

        if(loan.getReturned()){
            throw new LoanValidationException("book already returned");
        }

        Book book = loan.getBook();
        loan.setReturned(true);
        book.setAvailableCopies(book.getAvailableCopies()+loan.getStock());

        repositoryBook.save(book);
        repositoryLoan.save(loan);

        return mapper.toLoanResponse(loan);
    }

    @Override
    public boolean isPenalizedUser(Long userId) {
        User user = repositoryUser.findById(userId)
                .orElseThrow(
                        ()->new NotFoundException("User not found with id:"+userId));
        return user.isPenalized();
    }

    @Override
    @Transactional
    public void applyPenalty(Long userId, LocalDateTime expectedReturnDate) {
        User user = repositoryUser.findById(userId).orElseThrow(()->
                new NotFoundException("User not found with id:"+userId));
        user.setPenalized(true);
        user.setPenalityDate(expectedReturnDate);
        repositoryUser.save(user);
    }

    @Override
    public List<LoanResponse> getLoansByUserId(Long userId) {
        return repositoryLoan
                .findLoansByUserId(userId).stream()
                .map(item -> mapper.toLoanResponse(item)).toList();
    }
}

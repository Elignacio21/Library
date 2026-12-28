package com.github.Ignacio.my_Library_In_Spring.DTOs;

import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.*;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.SimplyUser;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserResponse;
import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * Mapper class for converting between entities and DTOs.
 */
@Component
public class Mapper {
    @Autowired
    private RepositoryBook repositoryBook;
    @Autowired
    private  RepositoryUser repositoryUser;

    /**
     * Converts a BookRequest DTO to a Book entity.
     *
     * @param request the BookRequest DTO containing book details
     * @param author  the Author entity associated with the book
     * @return the Book entity
     */
    public Book toEntityBook(BookRequest request, Author author){
        return Book.builder()
                .title(request.getTitle())
                .author(author)
                .editorial(request.getEditorial())
                .gender(request.getGender())
                .yearOfPublication(request.getYearOfPublication())
                .build();
    }

    /**
     * Converts a BookRequest DTO to a Book entity, initializing both available and total copies with the stock value.
     *
     * @param request the BookRequest DTO containing book details
     * @param author  the Author entity associated with the book
     * @return the Book entity
     */
    public Book toEntityBookCreate(BookCreateRequest request, Author author){
        if(!Genre.isValid(request.getGender().name())){
            throw new IllegalArgumentException("Invalid genre: " + request.getGender());
        }

        return Book.builder()
                .title(request.getTitle())
                .author(author)
                .editorial(request.getEditorial())
                .gender(request.getGender())
                .availableCopies(request.getStock())
                .totalCopies(request.getStock())
                .yearOfPublication(request.getYearOfPublication())
                .build();
    }

    /**
     * Converts a Book entity to a BookResponse DTO.
     *
     * @param request the Book entity
     * @return the BookResponse DTO
     */
    public BookResponse toBookResponse(Book request){
        if(!Genre.isValid(request.getGender().name())){
            throw new IllegalArgumentException("Invalid genre: " + request.getGender());
        }

        return BookResponse.builder()
                .id(request.getId())
                .title(request.getTitle())
                .authorName(request.getAuthor().getName())
                .authorId(request.getAuthor().getId())
                .gender((request.getGender().name()))
                .availableCopies(request.getAvailableCopies())
                .totalCopies(request.getTotalCopies())
                .available(request.isAvailable())
                .build();
    }

    /**
     * Converts an AuthorRequest DTO to an Author entity.
     *
     * @param request the AuthorRequest DTO containing author details
     * @return the Author entity
     */
    public Author toEntityAuthor(AuthorRequest request){
        return Author.builder()
                .name(request.getName())
                .nationality(request.getNationality())
                .biography(request.getBiography())
                .build();
    }

    /**
     * Converts an Author entity to an AuthorResponse DTO.
     *
     * @param request the Author entity
     * @return the AuthorResponse DTO
     */
    public AuthorResponse toAuthorResponse(Author request){
        return AuthorResponse.builder()
                .id(request.getId())
                .name(request.getName())
                .nationality(request.getNationality())
                .biography(request.getBiography())
                .build();
    }

    /**
     * Converts a UserRequest DTO to a User entity.
     *
     * @param request the UserRequest DTO containing user details
     * @return the User entity
     */
    public User toUserEntity(UserRequest request){
        return  User.builder()
                .name(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .roles(new ArrayList<>()).build();
    }

    public UserResponse toUserResponse(User user, String token){
        return UserResponse.builder()
                .username(user.getName())
                .token(token)
                .roles(user.getRoles())
                .build();
    }

    /**
     * Converts a User entity to a UserPublicResponse DTO.
     *
     * @param user the User entity
     * @return the UserPublicResponse DTO
     */
    public UserPublicResponse toUserPublicResponse(User user){
        return UserPublicResponse.builder()
                .id(user.getId())
                .username(user.getName())
                .roles(user.getRoles())
                .isPenalized(user.isPenalized())
                .penalityDate(user.getPenalityDate())
                .build();
    }

    /**
     * Converts a Loan entity to a LoanResponse DTO.
     *
     * @param loan the Loan entity
     * @return the LoanResponse DTO
     */
    public LoanResponse toLoanResponse(Loan loan){
        Book book = repositoryBook.findById(loan.getBook().getId())
                .orElseThrow(() -> new NotFoundException("Book with id "+loan.getBook().getId()+"for mapping"));

        User user = repositoryUser.findById(loan.getUser().getId())
                .orElseThrow(() -> new NotFoundException("Book with id "+loan.getBook().getId()+" for mapping"));

        return toLoanResponse(loan, book, user);
    }

    public LoanResponse toLoanResponse(Loan loan, Book book, User user){
        SimplyBook simplyBook = new SimplyBook(book.getId(), book.getTitle());
        SimplyUser simplyUser = new SimplyUser(user.getId(),user.getName());

        return LoanResponse.builder()
                .id(loan.getId())
                .stock(loan.getStock())
                .book(simplyBook)
                .user(simplyUser)
                .loanDate(loan.getLoanDate())
                .dueDate(loan.getDueDate())
                .returnedAt(loan.getReturnedAt())
                .returned(loan.isReturned())
                .build();
    }

    /**
     * Converts a LoanRequest DTO to a Loan entity.
     *
     * @param loan the LoanRequest DTO containing loan details
     * @param user the authenticated user who owns the loan
     * @return the Loan entity
     */
    public Loan toLoanEntity(LoanRequest loan, User user){
        Book book = repositoryBook.findById(loan.getBookId())
                .orElseThrow(() -> new NotFoundException("Book with id "+loan.getBookId()+"for mapping"));

        return toLoanEntity(loan, user, book);
    }

    public Loan toLoanEntity(LoanRequest loan, User user, Book book){
        return Loan.builder()
                .stock(loan.getStock())
                .book(book)
                .user(user).build();
    }

}

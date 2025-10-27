package com.github.Ignacio.my_Library_In_Spring.DTOs;

import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.SimplyBook;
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

    public Book toEntityBook(BookRequest request, Author author){
        return Book.builder()
                .title(request.getTitle())
                .author(author)
                .editorial(request.getEditorial())
                .gender(request.getGender())
                .yearOfPublication(request.getYearOfPublication())
                .build();
    }

    public BookResponse toBookResponse(Book request){
        return BookResponse.builder()
                .id(request.getId())
                .title(request.getTitle())
                .authorName(request.getAuthor().getName())
                .authorId(request.getAuthor().getId())
                .gender(request.getGender())
                .availableCopies(request.getAvailableCopies())
                .totalCopies(request.getTotalCopies())
                .available(request.isAvailable())
                .build();
    }

    public Author toEntityAuthor(AuthorRequest request){
        return Author.builder()
                .name(request.getName())
                .nationality(request.getNationality())
                .biography(request.getBiography())
                .build();
    }

    public AuthorResponse toAuthorResponse(Author request){
        return AuthorResponse.builder()
                .id(request.getId())
                .name(request.getName())
                .nationality(request.getNationality())
                .biography(request.getBiography())
                .build();
    }

    public User toUserEntity(UserRequest request){
        return  User.builder()
                .name(request.getUsername())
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

    public UserPublicResponse toUserPublicResponse(User user){
        return UserPublicResponse.builder()
                .id(user.getId())
                .username(user.getName())
                .roles(user.getRoles())
                .isPenalized(user.isPenalized())
                .penalityDate(user.getPenalityDate())
                .build();
    }

    public LoanResponse toLoanResponse(Loan loan){
        Book book = repositoryBook.findById(loan.getBook().getId())
                .orElseThrow(() -> new NotFoundException("Book with id "+loan.getBook().getId()+"for mapping"));

        User user = repositoryUser.findById(loan.getUser().getId())
                .orElseThrow(() -> new NotFoundException("Book with id "+loan.getBook().getId()+" for mapping"));

        SimplyBook simplyBook = new SimplyBook(book.getId(), book.getTitle());
        SimplyUser simplyUser = new SimplyUser(user.getId(),user.getName());

        return LoanResponse.builder()
                .stock(loan.getStock())
                .book(simplyBook)
                .user(simplyUser)
                .loanDate(loan.getLoanDate())
                .returnDate(loan.getReturnDate())
                .returned(loan.isReturned())
                .build();
    }

    public Loan toLoanEntity(LoanRequest loan){
        Book book = repositoryBook.findById(loan.getBookId())
                .orElseThrow(() -> new NotFoundException("Book with id "+loan.getBookId()+"for mapping"));

        User user = repositoryUser.findById(loan.getIdUser())
                .orElseThrow(() -> new NotFoundException("Book with id "+loan.getIdUser()+" for mapping"));


        return Loan.builder()
                .stock(loan.getStock())
                .book(book)
                .user(user).build();
    }

}

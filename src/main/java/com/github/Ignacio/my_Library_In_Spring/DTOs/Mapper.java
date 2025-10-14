package com.github.Ignacio.my_Library_In_Spring.DTOs;

import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Mapper {

    public Book toEntityBook(BookRequest request,Author author){
        return new Book(request.getTitle()
                ,author
                ,request.getEditorial()
                ,request.getGender()
                ,request.getYearOfPublication(),
                100//modify
        );
    }

    public BookResponse toBookResponse(Book request){
        return new BookResponse(
                request.getId(),
                request.getTitle(),
                request.getAuthor().getName(),
                request.getAuthor().getId(),
                request.getGender(),
                request.getAvailableCopies(),
                request.getTotalCopies(),
                request.getAvailable()
        );
    }

    public Author toEntityAuthor(AuthorRequest request){
        return new Author(request.getName(),request.getNationality(), request.getBiography());
    }

    public AuthorResponse toAuthorResponse(Author request){
        return  new AuthorResponse(request.getId(), request.getName(), request.getNationality(), request.getBiography());
    }

    public User toUserEntity(UserRequest request){
        return new User(
                request.getUsername(),
                request.getPassword(),
                null,
                new ArrayList<>()
        );
    }

    public UserResponse toUserResponse(User user, String token){
        return new UserResponse(
                user.getName(),
                token,
                user.getRoles()
        );
    }

    public UserPublicResponse toUserPublicResponse(User user){
        return new UserPublicResponse(
                user.getId()
                , user.getName()
                ,user.getRoles());
    }

}

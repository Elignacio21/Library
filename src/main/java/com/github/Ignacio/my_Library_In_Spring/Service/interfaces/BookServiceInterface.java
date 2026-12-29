package com.github.Ignacio.my_Library_In_Spring.Service.interfaces;

import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookCreateRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookPatchRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookResponse;

import java.util.List;


/**
 * Interface for Book Service defining book-related operations.
 */
public interface BookServiceInterface {
    List<BookResponse> getBookByName(String name);
    BookResponse getBookById(Long id);

    BookResponse postBook(BookCreateRequest input);

    boolean deleteBookById(Long id);

    BookResponse putBookById(Long id,BookRequest update);
    BookResponse putBookByName(String name,BookRequest update);

    BookResponse patchBookById(Long id, BookPatchRequest input);
    BookResponse patchBookByName(String name, BookPatchRequest input);
}

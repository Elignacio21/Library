package com.github.Ignacio.my_Library_In_Spring.Service.interfaces;

import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorResponse;

import java.util.List;
import java.util.Map;

/**
 * Interface for Author Service defining author-related operations.
 */
public interface AuthorServiceInterface {
    List<AuthorResponse> getAllAuthors();
    AuthorResponse getAuthorById(Long id);
    AuthorResponse getAuthorByName(String name);

    AuthorResponse post(AuthorRequest request);

    AuthorResponse putAuthorById(Long id,AuthorRequest request);
    AuthorResponse putAuthorByName(String name,AuthorRequest request);

    AuthorResponse patchAuthorById(Long id, Map<String,Object> updates);
    AuthorResponse patchAuthorByName(String name,Map<String,Object> updates);


    boolean deleteAuthorById(Long id);
}

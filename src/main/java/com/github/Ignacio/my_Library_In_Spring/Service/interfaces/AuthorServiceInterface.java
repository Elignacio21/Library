package com.github.Ignacio.my_Library_In_Spring.Service.interfaces;

import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorPatchRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorResponse;

import java.util.List;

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

    AuthorResponse patchAuthorById(Long id, AuthorPatchRequest updates);
    AuthorResponse patchAuthorByName(String name, AuthorPatchRequest updates);


    boolean deleteAuthorById(Long id);
}

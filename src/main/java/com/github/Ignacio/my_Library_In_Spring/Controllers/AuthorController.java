package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorPatchRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorResponse;
import com.github.Ignacio.my_Library_In_Spring.Service.AuthorService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsible for handling author-related requests.
 */
@RestController
@RequestMapping("/authors")
public class AuthorController {

    private static final Logger logger = LoggerFactory.getLogger(AuthorController.class);

    @Autowired
    private AuthorService service;

    /**
     * Retrieves all authors.
     *
     * @return ResponseEntity containing the list of authors or no content status
     */
    @GetMapping
    public ResponseEntity<List<AuthorResponse>> getAllAuthors() {
        logger.info("Request to get all authors");
        List<AuthorResponse> authors = service.getAllAuthors();

        if (authors.isEmpty()) {
            logger.info("No authors found, returning no content");
            return ResponseEntity.noContent().build();
        }

        logger.info("Returning {} authors", authors.size());
        return ResponseEntity.ok(authors);
    }

    /**
     * Retrieves an author by their ID.
     *
     * @param id the ID of the author
     * @return ResponseEntity containing the author details
     */
    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponse> getAuthorById(@PathVariable Long id) {
        logger.info("Request to get author by id: {}", id);
        AuthorResponse response = service.getAuthorById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an author by their name.
     *
     * @param name the name of the author
     * @return ResponseEntity containing the author details
     */
    @GetMapping("/name/{name}")
    public ResponseEntity<AuthorResponse> getAuthorByName(@PathVariable String name) {
        logger.info("Request to get author by name: {}", name);
        AuthorResponse response = service.getAuthorByName(name);
        return ResponseEntity.ok(response);
    }

    /**
     * Creates a new author.
     *
     * @param input the author request data
     * @return ResponseEntity containing the created author details
     */
    @PostMapping
    public ResponseEntity<AuthorResponse> postAuthor(@RequestBody @Valid AuthorRequest input) {
        logger.info("Request to create new author");
        AuthorResponse response = service.post(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Updates an existing author by their ID.
     *
     * @param id      the ID of the author to update
     * @param request the author request data
     * @return ResponseEntity containing the updated author details
     */
    @PutMapping("/{id}")
    public ResponseEntity<AuthorResponse> putAuthorById(@PathVariable Long id,
                                                        @RequestBody @Valid AuthorRequest request) {
        logger.info("Request to update author by id: {}", id);
        AuthorResponse response = service.putAuthorById(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing author by their name.
     *
     * @param name    the name of the author to update
     * @param request the author request data
     * @return ResponseEntity containing the updated author details
     */
    @PutMapping("/name/{name}")
    public ResponseEntity<AuthorResponse> putAuthorByName(@PathVariable String name,
                                                          @RequestBody @Valid AuthorRequest request) {
        logger.info("Request to update author by name: {}", name);
        AuthorResponse response = service.putAuthorByName(name, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Partially updates an existing author by their ID.
     *
     * @param id      the ID of the author to update
     * @param updates the optional author fields to update
     * @return ResponseEntity containing the updated author details
     */
    @PatchMapping("/{id}")
    public ResponseEntity<AuthorResponse> patchAuthorById(@PathVariable Long id,
                                                          @Valid @RequestBody AuthorPatchRequest updates) {
        logger.info("Request to patch author by id: {}", id);
        AuthorResponse response = service.patchAuthorById(id, updates);
        return ResponseEntity.ok(response);
    }

    /**
     * Partially updates an existing author by their name.
     *
     * @param name    the name of the author to update
     * @param updates the optional author fields to update
     * @return ResponseEntity containing the updated author details
     */
    @PatchMapping("/name/{name}")
    public ResponseEntity<AuthorResponse> patchAuthorByName(@PathVariable String name,
                                                            @Valid @RequestBody AuthorPatchRequest updates) {
        logger.info("Request to patch author by name: {}", name);
        AuthorResponse response = service.patchAuthorByName(name, updates);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an author by their ID.
     *
     * @param id the ID of the author to delete
     * @return ResponseEntity with no content status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuthorById(@PathVariable Long id) {
        logger.info("Request to delete author by id: {}", id);
        service.deleteAuthorById(id);
        return ResponseEntity.noContent().build();
    }
}

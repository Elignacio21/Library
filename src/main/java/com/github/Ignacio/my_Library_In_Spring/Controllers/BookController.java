package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookCreateRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookPatchRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import com.github.Ignacio.my_Library_In_Spring.Service.BookService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsible for handling book-related requests.
 */
@RestController
@RequestMapping("/books")
public class BookController {

    private static final Logger logger = LoggerFactory.getLogger(BookController.class);

    @Autowired
    private BookService service;

    /**
     * Retrieves all books.
     *
     * @return ResponseEntity containing the list of books
     */
    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooks(){
        logger.info("Requesting all books");
        List<BookResponse> list = service.getAllBooks();
        logger.info("Found {} books", list.size());
        return ResponseEntity.ok(list);
    }

    /**
     * Retrieves a book by its ID.
     *
     * @param id the ID of the book
     * @return ResponseEntity containing the book details
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id){
        logger.info("Searching for book with ID: {}", id);
        BookResponse response = service.getBookById(id);
        logger.debug("Book found: {}", response.getTitle());
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves books by their title.
     *
     * @param name the title of the books
     * @return ResponseEntity containing the matching books
     */
    @GetMapping("/name/{name}")
    public ResponseEntity<List<BookResponse>> getBooksByName(@PathVariable String name){
        logger.info("Searching for books with title: {}", name);
        List<BookResponse> response = service.getBookByName(name);
        logger.info("Found {} books with title: {}", response.size(), name);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves books that are available.
     *
     * @return ResponseEntity containing the list of available books
     */
    @GetMapping("/isAvailable")
    public ResponseEntity<List<BookResponse>> getBooksAvailable(){
        logger.info("Looking book if is available");
        List<BookResponse> response = service.getBooksAvailable();
        logger.debug("Books found : {}",response.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves books that are not available.
     *
     * @return ResponseEntity containing the list of not available books
     */
    @GetMapping("/isNotAvailable")
    public ResponseEntity<List<BookResponse>> getBooksNotAvailable(){
        logger.info("Looking book if is not available ");
        List<BookResponse> response = service.getBooksNotAvailable();
        logger.debug("Books {} found",response.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves books by their gender.
     * @param gender the gender of the books
     * @return ResponseEntity containing the list of books with the specified gender
     */
    @GetMapping("/gender/{gender}")
    public ResponseEntity<List<BookResponse>> getBooksByGender(@PathVariable Genre gender){
        logger.info("Searching book by gender: {}",gender);
        List<BookResponse> response = service.getBookByGender(gender);
        logger.debug("Books with gender size: {}",response.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Creates a new book.
     *
     * @param input the book request data
     * @return ResponseEntity containing the created book details
     */
    @PostMapping
    public ResponseEntity<?> postBook(@RequestBody @Valid BookCreateRequest input){
        logger.info("Creating new book: {}", input.getTitle());
        BookResponse response = service.postBook(input);
        logger.info("Book created successfully - ID: {}, Title: {}", response.getId(), response.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    /**
     * Partially updates a book by its ID.
     *
     * @param id the ID of the book to be updated
     * @param update the optional book fields to update
     * @return ResponseEntity containing the updated book details
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> patchBook(@PathVariable Long id, @Valid @RequestBody BookPatchRequest update){
        logger.info("Partially updating book ID: {}", id);
        BookResponse response = service.patchBookById(id,update);
        logger.info("Book ID: {} updated successfully", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Partially updates a book by its name.
     *
     * @param name the name of the book to be updated
     * @param update the optional book fields to update
     * @return ResponseEntity containing the updated book details
     */
    @PatchMapping("/name/{name}")
    public ResponseEntity<?> patchBookName(@PathVariable String name, @Valid @RequestBody BookPatchRequest update){
        logger.info("Partially updating book by name: {}", name);
        BookResponse response = service.patchBookByName(name,update);
        logger.info("Book '{}' updated successfully", name);
        return ResponseEntity.ok(response);
    }

    /**
     * Fully updates a book by its ID.
     *
     * @param id the ID of the book to be updated
     * @param request the book request data
     * @return ResponseEntity containing the updated book details
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> putBookId(@PathVariable Long id,@RequestBody @Valid BookRequest request){
        logger.info("Fully updating book ID: {}", id);
        BookResponse update = service.putBookById(id,request);
        logger.info("Book ID: {} fully updated", id);
        return ResponseEntity.ok(update);
    }

    /**
     * Fully updates a book by its name.
     *
     * @param name the name of the book to be updated
     * @param request the book request data
     * @return ResponseEntity containing the updated book details
     */
    @PutMapping("/name/{name}")
    public ResponseEntity<?> putBookName(@PathVariable String name,@RequestBody @Valid BookRequest request){
        logger.info("Fully updating book by name: {}", name);
        BookResponse update = service.putBookByName(name,request);
        logger.info("Book '{}' fully updated", name);
        return ResponseEntity.ok(update);
    }

    /**
     * Deletes a book by its ID.
     *
     * @param id the ID of the book to be deleted
     * @return ResponseEntity indicating the result of the deletion
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id){
        boolean result = service.deleteBookById(id);
        return ResponseEntity.ok(result);
    }
}
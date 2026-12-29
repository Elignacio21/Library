package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.*;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookCreateRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookPatchRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.ConflictException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotAuthorAvailableException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotBooksAvailableException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryAuthor;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Service.interfaces.BookServiceInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing books in the library system.
 * Implements the BookServiceInterface to provide CRUD operations and additional functionalities.
 */
@Service
@Transactional(readOnly = true)
public class BookService implements BookServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    @Autowired
    private RepositoryBook repoBook;

    @Autowired
    private RepositoryAuthor repoAuthor;

    @Autowired
    private RepositoryLoan repoLoan;

    @Autowired
    private Mapper mapper;

    /**
     * Retrieves all books from the repository.
     *
     * @return a list of BookResponse objects representing all books
     */
    public List<BookResponse> getAllBooks(){
        logger.info("entering the method getAllBooks");
        List<BookResponse> list = repoBook.findAll().stream().map(elem -> mapper.toBookResponse(elem)).toList();
        logger.info("books Retrieved {} :",list.size());
        return list;
    }

    /**
     * Retrieves books by their title.
     *
     * @param title the title of the book to retrieve
     * @return a list of BookResponse objects representing the found books
     * @throws NotFoundException if the book with the specified title is not found
     */
    @Override
    public List<BookResponse> getBookByName(String title) {
        logger.info("Searching book with title: {}",title);
        List<Book> books = repoBook.findByTitle(title);
        if (books.isEmpty()) {
            logger.error("book with name {} not found",title);
            throw new NotFoundException("Book with name: "+title+" not found");
        }
        logger.info("Found {} books with title: {}", books.size(), title);
        return books.stream().map(mapper::toBookResponse).toList();
    }

    /**
     * Retrieves a book by its ID.
     *
     * @param id the ID of the book to retrieve
     * @return a BookResponse object representing the found book
     * @throws NotFoundException if the book with the specified ID is not found
     */
    @Override
    public BookResponse getBookById(Long id) {
        logger.info("Searching book with id: {}",id);
        Book target = repoBook.findById(id)
                .orElseThrow(()->{
                    logger.error("book with id {} not found",id);
                   return new NotFoundException("Book with id: "+id+" not found");
                });
        logger.info("Found book id: {}",id);
        return mapper.toBookResponse(target);
    }

    /**
     * Adds a new book to the repository.
     *
     * @param input the BookRequest object containing book details
     * @return a BookResponse object representing the added book
     * @throws NotFoundException if the author with the specified ID is not found
     */
    @Override
    @Transactional
    public BookResponse postBook(BookCreateRequest input) {
        logger.info("Adding new book with title: {}", input.getTitle());

        Author author = repoAuthor.findById(input.getAuthorId())
                .orElseThrow(() -> new NotFoundException(
                        "Author not found with id: " + input.getAuthorId()
                ));

        logger.debug("Author found: {} - {}", author.getId(), author.getName());
        Book addBook = mapper.toEntityBookCreate(input,author);

        logger.debug("Saving new book: {}", addBook.getTitle());
        repoBook.save(addBook);

        logger.info("Book saved successfully with ID: {}", addBook.getId());
        return mapper.toBookResponse(addBook);
    }

    /**
     * Deletes a book by its ID.
     *
     * @param id the ID of the book to delete
     * @return true if the book was deleted successfully
     * @throws NotFoundException if the book with the specified ID is not found
     */
    @Override
    @Transactional
    public boolean deleteBookById(Long id) {
        if (repoLoan.existsByBookIdAndReturnedFalse(id)) {
            throw new ConflictException("Book with id: " + id + " is currently on loan and cannot be deleted");
        }
        if (repoLoan.existsByBookId(id)) {
            throw new ConflictException("Book with id: " + id + " has loan history and cannot be deleted");
        }

        logger.info("Attempting book with id: {}",id);
        return repoBook.findById(id)
                .map(book ->{
                    repoBook.delete(book);
                    logger.info("Book with id {} deleted successfully",id);
                    return true;
                }).orElseThrow(() -> {
                    logger.error("Book with id {} not found for deletion",id);
                    return new NotFoundException("Book not with id: "+id+" not deleted");
                });
    }

    /**
     * Updates a book by its ID.
     *
     * @param id     the ID of the book to update
     * @param update the BookRequest object containing updated book details
     * @return a BookResponse object representing the updated book
     * @throws NotFoundException if the book or author with the specified IDs are not found
     */
    @Override
    @Transactional
    public BookResponse putBookById(Long id,BookRequest update) {
        logger.info("Updating book with id: {}", id);
        Book bookUpdate = repoBook.findById(id)
                .orElseThrow(() -> {
                    logger.error("Book with id {} not found for update",id);
                    return new NotFoundException("Book with id: "+id+" not found");
                });

        Author newAuthor = null;
        if (update.getAuthorId() != null &&
                !update.getAuthorId().equals(bookUpdate.getAuthor().getId())) {

            newAuthor = repoAuthor.findById(update.getAuthorId())
                    .orElseThrow(() -> {
                        logger.error("Author with id {} not found for update", update.getAuthorId());
                        return new NotFoundException("Author with id: " + update.getAuthorId() + " not found");
                    });
        }
        logger.info("Updating fields the book ");


        bookUpdate.setTitle(update.getTitle());
        bookUpdate.setGender(update.getGender());
        bookUpdate.setYearOfPublication(update.getYearOfPublication());
        bookUpdate.setEditorial(update.getEditorial());

        if (newAuthor != null) {
            bookUpdate.setAuthor(newAuthor);
            logger.debug("Author updated to: {} ", newAuthor.getId());
        }

        repoBook.save(bookUpdate);
        logger.info("Book with id {} updated successfully", id);
        return mapper.toBookResponse(bookUpdate);

    }

    private Book findUniqueBookByTitle(String title) {
        List<Book> books = repoBook.findByTitle(title);
        if (books.isEmpty()) {
            throw new NotFoundException("Book with title: " + title + " not found");
        }
        if (books.size() > 1) {
            throw new ConflictException("Multiple books found with title: " + title + "; update by ID instead");
        }
        return books.get(0);
    }

    /**
     * Updates a book by its title when the title identifies exactly one book.
     *
     * @param title  the title of the book to update
     * @param update the BookRequest object containing updated book details
     * @return a BookResponse object representing the updated book
     * @throws NotFoundException if no book with the specified title is found
     * @throws ConflictException if multiple books share the specified title
     */
    @Override
    @Transactional
    public BookResponse putBookByName(String title,BookRequest update) {
        Book book = findUniqueBookByTitle(title);
        return putBookById(book.getId(), update);
    }

    /**
     * Applies the supplied optional fields to a book entity.
     *
     * @param book the Book entity to be patched
     * @param update the optional book fields to apply
     */
    private void applyPatch(Book book, BookPatchRequest update) {
        if (update.getTitle() != null) {
            book.setTitle(update.getTitle());
        }
        if (update.getAuthorId() != null &&
                (book.getAuthor() == null || !update.getAuthorId().equals(book.getAuthor().getId()))) {
            Author author = repoAuthor.findById(update.getAuthorId())
                    .orElseThrow(() -> new NotFoundException("Author with id: " + update.getAuthorId() + " not found"));
            book.setAuthor(author);
        }
        if (update.getGender() != null) {
            book.setGender(update.getGender());
        }
        if (update.getYearOfPublication() != null) {
            book.setYearOfPublication(update.getYearOfPublication());
        }
        if (update.getEditorial() != null) {
            book.setEditorial(update.getEditorial());
        }
    }

    /**
     * Patches a book by its ID with the provided key-value pairs.
     *
     * @param id    the ID of the book to be patched
     * @param input the optional fields to be updated
     * @return a BookResponse object representing the patched book
     * @throws NotFoundException if the book with the specified ID is not found
     */
    @Override
    @Transactional
    public BookResponse patchBookById(Long id, BookPatchRequest input) {
        logger.info("patching book with id : {}", id);
        Book book = repoBook.findById(id).orElseThrow(() -> {
            logger.error("Book with id {} not found for patching", id);
            return new NotFoundException("Book with id: " + id + " not found");
        });
        applyPatch(book, input);
        Book bookUpdate = repoBook.save(book);
        logger.info("Book with id {} patching successfully", id);
        return mapper.toBookResponse(bookUpdate);
    }

    /**
     * Patches a book by its title when the title identifies exactly one book.
     *
     * @param title the title of the book to be patched
     * @param input the optional fields to be updated
     * @return a BookResponse object representing the patched book
     * @throws NotFoundException if no book with the specified title is found
     * @throws ConflictException if multiple books share the specified title
     */
    @Override
    @Transactional
    public BookResponse patchBookByName(String title, BookPatchRequest input) {
        Book book = findUniqueBookByTitle(title);
        return patchBookById(book.getId(), input);
    }

    /**
     * Retrieves all books that are marked as available.
     *
     * @return a list of BookResponse objects representing available books
     * @throws NotBooksAvailableException if no available books are found
     */
    public List<BookResponse> getBooksAvailable() {
        logger.info("Fetching all books marked as available");
        List<Book> list = repoBook.findBookIsAvailable();

        if (list.isEmpty()) {
            logger.warn("No available books found in the database");
            throw new NotBooksAvailableException("There are no books available");
        }

        logger.debug("Found {} available books", list.size());
        return list.stream().map(mapper::toBookResponse).toList();
    }

    /**
     * Retrieves all books that are marked as not available.
     *
     * @return a list of BookResponse objects representing unavailable books
     * @throws NotBooksAvailableException if no unavailable books are found
     */
    public List<BookResponse> getBooksNotAvailable() {
        logger.info("Fetching all books marked as not available");
        List<Book> list = repoBook.findBookIsNotAvailable();

        if (list.isEmpty()) {
            logger.warn("No unavailable books found in the database");
            throw new NotBooksAvailableException("There are no books marked as not available");
        }

        logger.debug("Found {} books marked as not available", list.size());
        return list.stream().map(mapper::toBookResponse).toList();
    }

    /**
     * Retrieves all books with available copies greater than the specified amount.
     *
     * @param cant the minimum number of available copies
     * @return a list of BookResponse objects representing books with
     * available copies greater than the specified amount
     * @throws IllegalArgumentException    if the specified amount is negative
     * @throws NotBooksAvailableException if no books meet the criteria
     */
    public List<BookResponse> getBookWithCopiesGreaterThan(Integer cant) {
        logger.info("Searching for books with copies greater than {}", cant);

        if (cant < 0) {
            logger.error("Invalid argument: negative number of copies ({})", cant);
            throw new IllegalArgumentException("The amount must be positive");
        }

        List<Book> list = repoBook.findBooksWithCopiesGreaterThan(cant);

        if (list.isEmpty()) {
            logger.warn("No books found with copies greater than {}", cant);
            throw new NotBooksAvailableException("There are no books with quantity " + cant + " available");
        }

        logger.debug("Found {} books with copies greater than {}", list.size(), cant);
        return list.stream().map(mapper::toBookResponse).toList();
    }

    /**
     * Retrieves all books by a specific gender.
     * @param gender the gender to filter books by
     * @return a list of BookResponse objects representing books of the specified gender
     * @throws NotBooksAvailableException if no books of the specified gender are found
     */
    public List<BookResponse> getBookByGender(Genre gender) {
        logger.info("Searching for books by gender: '{}'", gender);
        List<Book> list = repoBook.findBookByGender(gender);

        if (list.isEmpty()) {
            logger.warn("No books found for gender: '{}'", gender);
            throw new NotBooksAvailableException("Gender not registered");
        }

        logger.debug("Found {} books with gender '{}'", list.size(), gender);
        return list.stream().map(mapper::toBookResponse).toList();
    }

}

package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;

/**
 * Repository interface for managing Book entities.
 */
public interface RepositoryBook extends JpaRepository<Book,Long> {
    List<Book> findByTitle(String name);

    /**
     * Custom query to find books that are available.
     * @return A list of available books.
     */
    @Query("SELECT b FROM Book b WHERE b.availableCopies > 0")
    List<Book> findBookIsAvailable();
    
    /**
     * Custom query to find books that are not available.
     * @return A list of books that are not available.
     */
    @Query("SELECT b FROM Book b WHERE b.availableCopies = 0")
    List<Book> findBookIsNotAvailable();

    /**
     * Custom query to find books with available copies greater than a specified number.
     * @param minCopies The minimum number of available copies.
     * @return A list of books with available copies greater than the specified number.
     */
    @Query("SELECT b FROM Book b WHERE b.availableCopies > :minCopies")
    List<Book> findBooksWithCopiesGreaterThan(@Param("minCopies") Integer minCopies);

    /**
     * Custom query to find books by genre.
     * @param genre The genre of the book.
     * @return A list of books matching the specified genre.
     */
    @Query("SELECT b FROM Book b WHERE b.genre = :genre")
    List<Book> findBookByGenre(@Param("genre") Genre genre);

    boolean existsByAuthorId(Long authorId);
}

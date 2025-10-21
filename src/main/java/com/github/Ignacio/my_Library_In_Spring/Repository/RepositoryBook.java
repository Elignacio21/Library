package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.Optional;

public interface RepositoryBook extends JpaRepository<Book,Long> {
    Optional<Book> findByTitle(String name);

    @Query("SELECT b FROM Book b WHERE b.available IS TRUE")
    List<Book> findBookIsAvailable();

    @Query("SELECT b FROM Book b WHERE b.available IS FALSE")
    List<Book> findBookIsNotAvailable();

    @Query("SELECT b FROM Book b WHERE b.availableCopies > :minCopies")
    List<Book> findBooksWithCopiesGreaterThan(@Param("minCopies") Integer minCopies);

    @Query("SELECT b FROM Book b WHERE b.gender = :gender")
    List<Book> findBookByGender(@Param("gender")String gender);

}

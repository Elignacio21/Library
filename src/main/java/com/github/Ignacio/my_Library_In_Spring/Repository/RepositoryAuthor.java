package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Author entities.
 */
public interface RepositoryAuthor extends JpaRepository<Author,Long>{
    /**
     * Finds an author by their name.
     * @param name The name of the author.
     * @return An Optional containing the found author, or empty if not found.
     */
    Optional<Author> findByName(String name);

    /**
     * Custom query to find authors by nationality.
     * @param nationality The nationality of the author.
     * @return A list of authors matching the specified nationality.
     */
    @Query("SELECT a FROM Author a WHERE a.nationality = :authorNationality")
    List<Author> findAuthorByNationality(@Param("authorNationality")String nationality);
}

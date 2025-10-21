package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepositoryAuthor extends JpaRepository<Author,Long>{
    Optional<Author> findByName(String name);

    @Query("SELECT a FROM Author a WHERE a.nationality = :authorNationality")
    List<Author> findAuthorByNationality(@Param("authorNationality")String nationality);
}

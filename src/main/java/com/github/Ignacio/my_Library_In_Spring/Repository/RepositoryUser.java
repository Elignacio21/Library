package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing User entities.
 */
public interface  RepositoryUser extends JpaRepository<User,Long> {

    Optional<User> findUserByName(String name);


    Optional<User> findByEmail(String email);

    /**
     * Custom query to find users who are penalized.
     * @return A list of penalized users.
     */
    @Query("SELECT u FROM User u WHERE u.isPenalized IS TRUE")
    List<User> findUserByIsPenalized();

    /**
     * Custom query to find users who are not penalized.
     * @return A list of users who are not penalized.
     */
    @Query("SELECT u FROM User u WHERE u.isPenalized IS FALSE")
    List<User> findUserByIsNotPenalized();

    @Query("SELECT u FROM User u WHERE u.penalityDate <= :CURRENT_DATE AND u.isPenalized IS TRUE")
    List<User> findUsersToRemovePenalty(@Param("CURRENT_DATE") LocalDateTime CURRENT_DATE);
}

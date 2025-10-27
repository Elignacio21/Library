package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing User entities.
 */
public interface    RepositoryUser extends JpaRepository<User,Long> {

    /**
     * Finds a user by their email.
     * @param email The email of the user.
     * @return An Optional containing the found user, or empty if not found.
     */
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
}

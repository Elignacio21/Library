package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


import java.util.List;
import java.util.Optional;

public interface    RepositoryUser extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.isPenalized IS TRUE")
    List<User> findUserByIsPenalized();

    @Query("SELECT u FROM User u WHERE u.isPenalized IS FALSE")
    List<User> findUserByIsNotPenalized();
}

package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface    RepositoryLoan extends JpaRepository<Loan,Long> {

    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId")
    List<Loan> findLoansByUserId(@Param("userId") Long userId);
}

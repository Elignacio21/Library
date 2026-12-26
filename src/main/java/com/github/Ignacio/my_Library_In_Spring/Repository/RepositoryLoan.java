package com.github.Ignacio.my_Library_In_Spring.Repository;

import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
/**
 * Repository interface for managing Loan entities.
 */
public interface RepositoryLoan extends JpaRepository<Loan,Long> {

    /**
     * Custom query to find loans by user ID.
     * @param userId The ID of the user.
     * @return A list of loans associated with the specified user ID.
     */
    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId")
    List<Loan> findLoansByUserId(@Param("userId") Long userId);

    @Query("SELECT l FROM Loan l WHERE l.returnDate < :currentDate AND l.returned = false")
    List<Loan> findOverdueLoans(@Param("currentDate") LocalDateTime currentDate);

    boolean  existsByBookIdAndReturnedFalse(Long bookId);

    boolean existsByBookId(Long bookId);

    boolean existsByUserId(Long userId);
}

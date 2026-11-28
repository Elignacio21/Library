package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for managing penalties related to overdue loans.
 */
@Component
public class PenaltyService {

    @Autowired
    private RepositoryLoan repositoryLoan;

    @Autowired
    private RepositoryUser repositoryUser;

    /**
     * Scheduled method to check for overdue loans and apply penalties to users.
     * Also removes penalties from users whose penalty period has expired.
     * This method runs every day at midnight.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void checkPenalties() {
        List<Loan> loans = repositoryLoan.findOverdueLoans(LocalDateTime.now());

        for(Loan loan : loans) {

            User user = loan.getUser();
            LocalDateTime returnDate = loan.getReturnDate();
            user.setPenalized(true);
            user.setPenalityDate(returnDate.plusDays(5));
            loan.setReturnDate(returnDate.plusDays(2));
            repositoryLoan.save(loan);
        }

        List<User> users = repositoryUser.findUsersToRemovePenalty(LocalDateTime.now());

        for(User user : users) {
            user.setPenalized(false);
            user.setPenalityDate(null);
            repositoryUser.save(user);
        }
    }
}

package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for managing penalties related to overdue loans.
 */
@Component
@Transactional(readOnly = true)
public class PenaltyService {

    @Autowired
    private RepositoryLoan repositoryLoan;

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private Clock clock;

    /**
     * Scheduled method to check for overdue loans and apply penalties to users.
     * Also removes penalties from users whose penalty period has expired.
     * A penalty lasts five days from the first check that detects an overdue loan, and each loan
     * triggers this penalty only once.
     * This method runs every day at midnight.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void checkPenalties() {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Loan> loans = repositoryLoan.findOverdueLoans(now);

        for(Loan loan : loans) {
            if (loan.isPenaltyApplied()) {
                continue;
            }
            User user = loan.getUser();
            LocalDateTime penaltyEnd = now.plusDays(5);
            if (!user.isPenalized() || user.getPenalityDate() == null
                    || user.getPenalityDate().isBefore(penaltyEnd)) {
                user.setPenalized(true);
                user.setPenalityDate(penaltyEnd);
                repositoryUser.save(user);
            }
            loan.setPenaltyApplied(true);
            repositoryLoan.save(loan);
        }

        List<User> users = repositoryUser.findUsersToRemovePenalty(now);

        for(User user : users) {
            user.setPenalized(false);
            user.setPenalityDate(null);
            repositoryUser.save(user);
        }
    }
}

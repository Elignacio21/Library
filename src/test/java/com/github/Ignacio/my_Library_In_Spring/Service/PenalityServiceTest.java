package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PenalityServiceTest {
    @Mock
    private RepositoryLoan repositoryLoan;
    @Mock
    private RepositoryUser repositoryUser;
    @InjectMocks
    private PenaltyService underTest;

    @Test
    void checkPenalties_shouldPenalizeUserWithOverdueLoan() {
        LocalDateTime dueDate = LocalDateTime.now().minusDays(3);
        User user = User.builder().id(1L).name("john").build();
        Loan loan = Loan.builder().id(1L).user(user).returnDate(dueDate).build();

        when(repositoryLoan.findOverdueLoans(any(LocalDateTime.class))).thenReturn(List.of(loan));
        when(repositoryUser.findUsersToRemovePenalty(any(LocalDateTime.class))).thenReturn(List.of());

        underTest.checkPenalties();

        assertTrue(user.isPenalized());
        assertEquals(dueDate.plusDays(5), user.getPenalityDate());
        assertEquals(dueDate.plusDays(2), loan.getReturnDate());
        verify(repositoryLoan).save(loan);
    }

    @Test
    void checkPenalties_shouldLiftExpiredPenalty() {
        User user = User.builder().id(2L).name("ana").build();
        user.setPenalized(true);
        user.setPenalityDate(LocalDateTime.now().minusDays(1));

        when(repositoryLoan.findOverdueLoans(any(LocalDateTime.class))).thenReturn(List.of());
        when(repositoryUser.findUsersToRemovePenalty(any(LocalDateTime.class))).thenReturn(List.of(user));

        underTest.checkPenalties();

        assertFalse(user.isPenalized());
        assertNull(user.getPenalityDate());
        verify(repositoryUser).save(user);
        verify(repositoryLoan, never()).save(any());
    }
}

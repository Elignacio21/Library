package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PenalityServiceTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 28, 0, 0);

    @Mock
    private RepositoryLoan repositoryLoan;
    @Mock
    private RepositoryUser repositoryUser;
    @Mock
    private Clock clock;
    @InjectMocks
    private PenaltyService underTest;

    @BeforeEach
    void setUp() {
        when(clock.instant()).thenReturn(NOW.toInstant(ZoneOffset.UTC));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10})
    void checkPenalties_shouldPenalizeOnceFromDetectionTimeAndKeepDueDate(int overdueDays) {
        LocalDateTime dueDate = NOW.minusDays(overdueDays);
        User user = User.builder().id(1L).name("john").build();
        Loan loan = Loan.builder().id(1L).user(user).dueDate(dueDate).build();

        when(repositoryLoan.findOverdueLoans(any(LocalDateTime.class))).thenReturn(List.of(loan));
        when(repositoryUser.findUsersToRemovePenalty(any(LocalDateTime.class))).thenReturn(List.of());

        underTest.checkPenalties();

        assertTrue(user.isPenalized());
        assertEquals(NOW.plusDays(5), user.getPenalityDate());
        assertEquals(dueDate, loan.getDueDate());
        assertTrue(loan.isPenaltyApplied());
        verify(repositoryLoan).save(loan);
        verify(repositoryUser).save(user);
        verify(repositoryLoan).findOverdueLoans(NOW);
    }

    @Test
    void checkPenalties_shouldNotPenalizeTheSameLoanAgainAfterPenaltyExpires() {
        LocalDateTime nextDay = NOW.plusDays(1);
        when(clock.instant()).thenReturn(
                NOW.toInstant(ZoneOffset.UTC),
                NOW.toInstant(ZoneOffset.UTC),
                nextDay.toInstant(ZoneOffset.UTC),
                nextDay.toInstant(ZoneOffset.UTC));
        User user = User.builder().id(1L).name("john").build();
        Loan loan = Loan.builder().id(1L).user(user).dueDate(NOW.minusDays(1)).build();
        when(repositoryLoan.findOverdueLoans(any(LocalDateTime.class))).thenReturn(List.of(loan));
        when(repositoryUser.findUsersToRemovePenalty(any(LocalDateTime.class))).thenReturn(List.of());

        underTest.checkPenalties();
        underTest.checkPenalties();

        assertEquals(NOW.plusDays(5), user.getPenalityDate());
        assertEquals(NOW.minusDays(1), loan.getDueDate());
        verify(repositoryLoan, times(1)).save(loan);
        verify(repositoryUser, times(1)).save(user);
    }

    @Test
    void checkPenalties_shouldLiftExpiredPenalty() {
        User user = User.builder().id(2L).name("ana").build();
        user.setPenalized(true);
        user.setPenalityDate(NOW.minusDays(1));

        when(repositoryLoan.findOverdueLoans(any(LocalDateTime.class))).thenReturn(List.of());
        when(repositoryUser.findUsersToRemovePenalty(any(LocalDateTime.class))).thenReturn(List.of(user));

        underTest.checkPenalties();

        assertFalse(user.isPenalized());
        assertNull(user.getPenalityDate());
        verify(repositoryUser).save(user);
        verify(repositoryLoan, never()).save(any());
    }
}

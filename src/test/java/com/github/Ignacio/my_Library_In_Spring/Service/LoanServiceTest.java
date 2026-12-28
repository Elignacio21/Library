package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.Mapper;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.SimplyBook;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanItemRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.LoanResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.loan.MultipleLoanRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.SimplyUser;
import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.LoanValidationException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.UnauthorizedUserException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private Mapper mapper;

    @Mock
    private RepositoryUser repositoryUser;

    @Mock
    private RepositoryLoan repositoryLoan;

    @Mock
    private RepositoryBook repositoryBook;

    @Mock
    private Clock clock;

    @InjectMocks
    private LoanService underTest;

    @Captor
    private ArgumentCaptor<Loan> loanCaptor;

    @Captor
    private ArgumentCaptor<Book> bookCaptor;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private User user;
    private Book book;
    private Loan loan;
    private LoanRequest loanRequest;
    private LoanResponse loanResponse;

    @BeforeEach
    void setUp() {
        Author author = Author.builder()
                .id(1L)
                .name("Isabel Allende")
                .nationality("Chile")
                .biography("Escritora chilena.")
                .books(new ArrayList<>())
                .build();

        book = Book.builder()
                .id(1L)
                .title("Fahrenheit 451")
                .author(author)
                .editorial("Ballantine Books")
                .gender(Genre.SCIENCE_FICTION)
                .yearOfPublication(1953)
                .totalCopies(20)
                .availableCopies(10)
                .loans(new ArrayList<>())
                .build();

        user = User.builder()
                .id(1L)
                .name("agustin")
                .email("agustin@gmail.com")
                .password("encodedPassword123")
                .roles(List.of(Role.ROLE_USER))
                .isPenalized(false)
                .penalityDate(null)
                .build();

        loan = Loan.builder()
                .id(1L)
                .stock(2)
                .book(book)
                .user(user)
                .loanDate(LocalDateTime.of(2026, 12, 1, 10, 0))
                .returned(false)
                .build();

        loanRequest = new LoanRequest(1L, 2);

        loanResponse = LoanResponse.builder()
                .id(loan.getId())
                .stock(loan.getStock())
                .book(new SimplyBook(book.getId(), book.getTitle()))
                .user(new SimplyUser(user.getId(), user.getName()))
                .loanDate(loan.getLoanDate())
                .dueDate(loan.getLoanDate().plusDays(10))
                .returnedAt(loan.getReturnedAt())
                .returned(loan.isReturned())
                .build();
    }

    @Test
    void createLoan() {
        //given
        when(repositoryUser.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(repositoryBook.findById(book.getId())).thenReturn(Optional.of(book));
        when(mapper.toLoanEntity(loanRequest, user, book)).thenReturn(loan);
        when(repositoryBook.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repositoryLoan.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toLoanResponse(loan, book, user)).thenReturn(loanResponse);

        //when
        LoanResponse result = underTest.createLoan(loanRequest, user.getEmail());

        //then
        verify(repositoryBook).save(bookCaptor.capture());
        verify(repositoryLoan).save(loanCaptor.capture());
        verify(mapper).toLoanEntity(loanRequest, user, book);
        verify(mapper).toLoanResponse(loan, book, user);
        verify(repositoryUser, times(1)).findByEmail(user.getEmail());
        verify(repositoryUser, never()).findById(user.getId());
        verify(repositoryBook, times(1)).findById(book.getId());

        assertEquals(8, bookCaptor.getValue().getAvailableCopies());
        assertEquals(loanCaptor.getValue().getLoanDate().plusDays(10), loanCaptor.getValue().getDueDate());
        assertThat(result).usingRecursiveComparison().isEqualTo(loanResponse);
    }

    @Test
    void createLoan_shouldThrowException_whenStockIsZeroOrNegative() {
        //given
        LoanRequest invalidStockRequest = new LoanRequest(1L, 0);
        when(repositoryUser.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(repositoryBook.findById(book.getId())).thenReturn(Optional.of(book));

        //when + then
        assertThatThrownBy(() -> underTest.createLoan(invalidStockRequest, user.getEmail()))
                .isInstanceOf(LoanValidationException.class)
                .hasMessageContaining("you must request 1 or more books");
        verify(repositoryBook, never()).save(any());
        verify(repositoryLoan, never()).save(any());
    }

    @Test
    void createLoan_shouldThrowException_whenUserIsPenalized() {
        //given
        user.setPenalized(true);
        when(repositoryUser.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(repositoryBook.findById(book.getId())).thenReturn(Optional.of(book));

        //when + then
        assertThatThrownBy(() -> underTest.createLoan(loanRequest, user.getEmail()))
                .isInstanceOf(UnauthorizedUserException.class)
                .hasMessageContaining("Unauthorized user: account is penalized.");
        verify(repositoryBook, never()).save(any());
        verify(repositoryLoan, never()).save(any());
    }

    @Test
    void createLoan_shouldThrowException_whenBookOutOfStock() {
        //given
        book.setAvailableCopies(0);
        when(repositoryUser.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(repositoryBook.findById(book.getId())).thenReturn(Optional.of(book));

        //when + then
        assertThatThrownBy(() -> underTest.createLoan(loanRequest, user.getEmail()))
                .isInstanceOf(LoanValidationException.class)
                .hasMessageContaining("stock not available of book with id: 1");
        verify(repositoryBook, never()).save(any());
        verify(repositoryLoan, never()).save(any());
    }

    @Test
    void createLoan_shouldThrowException_whenRequestedStockExceedsAvailable() {
        //given
        LoanRequest excessRequest = new LoanRequest(1L, 15);
        when(repositoryUser.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(repositoryBook.findById(book.getId())).thenReturn(Optional.of(book));

        //when + then
        assertThatThrownBy(() -> underTest.createLoan(excessRequest, user.getEmail()))
                .isInstanceOf(LoanValidationException.class)
                .hasMessageContaining("The number of books requested exceeds the number available");
        verify(repositoryBook, never()).save(any());
        verify(repositoryLoan, never()).save(any());
    }

    @Test
    void createMultipleLoans() {
        //given
        LoanItemRequest item1 = LoanItemRequest.builder().bookId(1L).stock(2).build();
        LoanItemRequest item2 = LoanItemRequest.builder().bookId(1L).stock(3).build();
        MultipleLoanRequest multipleRequest = MultipleLoanRequest.builder()
                .bookIds(List.of(item1, item2))
                .build();

        when(repositoryUser.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(repositoryBook.findById(book.getId())).thenReturn(Optional.of(book));
        when(mapper.toLoanEntity(any(LoanRequest.class), any(User.class), any(Book.class))).thenReturn(loan);
        when(repositoryBook.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repositoryLoan.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toLoanResponse(any(Loan.class), any(Book.class), any(User.class))).thenReturn(loanResponse);

        //when
        List<LoanResponse> result = underTest.createMultipleLoans(multipleRequest, user.getEmail());

        //then
        assertEquals(2, result.size());
        verify(repositoryLoan, times(2)).save(any(Loan.class));
        verify(repositoryUser, times(1)).findByEmail(user.getEmail());
        verify(repositoryUser, never()).findById(user.getId());
        verify(repositoryBook, times(2)).findById(book.getId());
        verify(mapper, times(2)).toLoanEntity(any(LoanRequest.class), any(User.class), any(Book.class));
        verify(mapper, times(2)).toLoanResponse(any(Loan.class), any(Book.class), any(User.class));
    }

    @Test
    void createMultipleLoans_shouldThrowException_whenUserIsPenalized() {
        //given
        user.setPenalized(true);
        LoanItemRequest item1 = LoanItemRequest.builder().bookId(1L).stock(2).build();
        MultipleLoanRequest multipleRequest = MultipleLoanRequest.builder()
                .bookIds(List.of(item1))
                .build();

        when(repositoryUser.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        //when + then
        assertThatThrownBy(() -> underTest.createMultipleLoans(multipleRequest, user.getEmail()))
                .isInstanceOf(UnauthorizedUserException.class)
                .hasMessageContaining("Unauthorized user: account is penalized.");
        verify(repositoryUser, never()).findById(user.getId());
        verify(repositoryBook, never()).findById(any());
        verify(repositoryLoan, never()).save(any());
    }

    @Test
    void getLoanById() {
        //given
        when(repositoryLoan.findById(1L)).thenReturn(Optional.of(loan));
        when(mapper.toLoanResponse(loan)).thenReturn(loanResponse);

        //when
        LoanResponse result = underTest.getLoanById(1L);

        //then
        verify(repositoryLoan).findById(1L);
        verify(mapper).toLoanResponse(loanCaptor.capture());
        assertThat(loanCaptor.getValue()).isEqualTo(loan);
        assertThat(result).usingRecursiveComparison().isEqualTo(loanResponse);
    }

    @Test
    void getLoanById_shouldReturnException_whenLoanIdNotExist() {
        //given
        when(repositoryLoan.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.getLoanById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Loan with id: 1 not found");
        verify(mapper, never()).toLoanResponse(any());
    }

    @Test
    void returnLoan() {
        when(clock.instant()).thenReturn(Instant.parse("2026-12-14T10:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        //given
        when(repositoryLoan.findById(1L)).thenReturn(Optional.of(loan));
        when(repositoryBook.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repositoryLoan.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toLoanResponse(any(Loan.class))).thenReturn(loanResponse);

        //when
        LoanResponse result = underTest.returnLoan(1L);

        //then
        verify(repositoryBook).save(bookCaptor.capture());
        verify(repositoryLoan).save(loanCaptor.capture());

        assertTrue(loanCaptor.getValue().isReturned());
        assertEquals(LocalDateTime.of(2026, 12, 14, 10, 0), loanCaptor.getValue().getReturnedAt());
        assertEquals(12, bookCaptor.getValue().getAvailableCopies());
        assertThat(result).usingRecursiveComparison().isEqualTo(loanResponse);
    }

    @Test
    void returnLoan_shouldReturnException_whenLoanIdNotExist() {
        //given
        when(repositoryLoan.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.returnLoan(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Loan with id: 1 not found");
        verify(repositoryBook, never()).save(any());
        verify(repositoryLoan, never()).save(any());
    }

    @Test
    void returnLoan_shouldThrowException_whenLoanAlreadyReturned() {
        //given
        loan.setReturned(true);
        when(repositoryLoan.findById(1L)).thenReturn(Optional.of(loan));

        //when + then
        assertThatThrownBy(() -> underTest.returnLoan(1L))
                .isInstanceOf(LoanValidationException.class)
                .hasMessageContaining("book already returned");
        verify(repositoryBook, never()).save(any());
        verify(repositoryLoan, never()).save(any());
    }

    @Test
    void returnMultipleLoans() {
        when(clock.instant()).thenReturn(Instant.parse("2026-12-14T10:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        //given
        Loan loan2 = Loan.builder()
                .id(2L)
                .stock(1)
                .book(book)
                .user(user)
                .returned(false)
                .build();

        when(repositoryLoan.findById(1L)).thenReturn(Optional.of(loan));
        when(repositoryLoan.findById(2L)).thenReturn(Optional.of(loan2));
        when(repositoryBook.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repositoryLoan.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toLoanResponse(any(Loan.class))).thenReturn(loanResponse);

        //when
        List<LoanResponse> result = underTest.returnMultipleLoans(List.of(1L, 2L));

        //then
        assertEquals(2, result.size());
        verify(repositoryLoan, times(2)).save(any(Loan.class));
    }

    @Test
    void isPenalizedUser() {
        //given
        user.setPenalized(true);
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));

        //when
        boolean result = underTest.isPenalizedUser(1L);

        //then
        assertTrue(result);
        verify(repositoryUser).findById(1L);
    }

    @Test
    void isPenalizedUser_shouldReturnException_whenUserIdNotExist() {
        //given
        when(repositoryUser.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.isPenalizedUser(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User not found with id:1");
    }

    @Test
    void applyPenalty() {
        //given
        LocalDateTime expectedReturnDate = LocalDateTime.of(2026, 12, 20, 18, 0);
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));
        when(repositoryUser.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //when
        underTest.applyPenalty(1L, expectedReturnDate);

        //then
        verify(repositoryUser).save(userCaptor.capture());
        assertTrue(userCaptor.getValue().isPenalized());
        assertEquals(expectedReturnDate, userCaptor.getValue().getPenalityDate());
    }

    @Test
    void applyPenalty_shouldReturnException_whenUserIdNotExist() {
        //given
        LocalDateTime expectedReturnDate = LocalDateTime.of(2026, 12, 20, 18, 0);
        when(repositoryUser.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.applyPenalty(1L, expectedReturnDate))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User not found with id:1");
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void getLoansByUserId() {
        //given
        when(repositoryLoan.findLoansByUserId(1L)).thenReturn(List.of(loan));
        when(mapper.toLoanResponse(loan)).thenReturn(loanResponse);

        //when
        List<LoanResponse> result = underTest.getLoansByUserId(1L);

        //then
        assertEquals(1, result.size());
        assertThat(loanResponse).usingRecursiveComparison().isEqualTo(result.get(0));
        verify(repositoryLoan).findLoansByUserId(1L);
    }
}
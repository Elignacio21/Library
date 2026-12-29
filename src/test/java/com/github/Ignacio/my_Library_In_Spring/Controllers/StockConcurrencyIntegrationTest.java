package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryAuthor;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.JwtUtils;
import com.github.Ignacio.my_Library_In_Spring.Security.JwtTestTokenHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StockConcurrencyIntegrationTest {

    private static final int REQUEST_COUNT = 10;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryAuthor repositoryAuthor;

    @Autowired
    private RepositoryBook repositoryBook;

    @Autowired
    private RepositoryLoan repositoryLoan;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtils jwtUtils;

    private JwtTestTokenHelper tokenHelper;

    @BeforeEach
    void setUp() {
        cleanTables();
        tokenHelper = new JwtTestTokenHelper(repositoryUser, userDetailsService, jwtUtils);
    }

    @AfterEach
    void cleanTables() {
        repositoryLoan.deleteAll();
        repositoryBook.deleteAll();
        repositoryAuthor.deleteAll();
        repositoryUser.deleteAll();
    }

    @Test
    void onlyOneOfTenConcurrentLoanRequestsCanBorrowTheLastCopy() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "last-copy");
        Book book = createBook("last-copy-book", 1);

        List<HttpResult> results = runTogether(REQUEST_COUNT, ignored -> new HttpResult(mockMvc.perform(post("/loans")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId": %d, "stock": 1}
                                """.formatted(book.getId())))
                .andReturn()));

        assertThat(results.stream().filter(result -> result.status() == 200)).hasSize(1);
        assertThat(results.stream().filter(result -> result.status() != 200)).hasSize(REQUEST_COUNT - 1)
                .allSatisfy(result -> {
                    assertThat(result.status()).isIn(400, 409);
                    assertThat(result.body()).contains("\"code\":" + result.status());
                    if (result.status() == 400) {
                        assertThat(result.body()).contains("stock not available of book with id: " + book.getId());
                    } else {
                        assertThat(result.body()).contains("modified by another request");
                    }
                });
        assertThat(repositoryBook.findById(book.getId()).orElseThrow().getAvailableCopies()).isZero();
        assertThat(repositoryLoan.count()).isEqualTo(1);
    }

    @Test
    void concurrentReturnsKeepStockConsistentWithSuccessfullyReturnedLoans() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "parallel-returns");
        User user = repositoryUser.findByEmail("integration-role_user-parallel-returns@example.com")
                .orElseThrow();
        Book book = createBook("concurrent-return-book", 0);
        List<Long> loanIds = new ArrayList<>();
        for (int i = 0; i < REQUEST_COUNT; i++) {
            loanIds.add(repositoryLoan.save(Loan.builder()
                    .book(book)
                    .user(user)
                    .stock(1)
                    .dueDate(LocalDateTime.now().plusDays(10))
                    .returned(false)
                    .build()).getId());
        }

        List<HttpResult> results = runTogether(REQUEST_COUNT, index -> new HttpResult(mockMvc.perform(
                        patch("/loans/{id}", loanIds.get(index))
                                .header("Authorization", bearer(token)))
                .andReturn()));

        long successfulReturns = results.stream().filter(result -> result.status() == 200).count();
        assertThat(successfulReturns).isPositive();
        assertThat(results).allSatisfy(result -> assertThat(result.status()).isIn(200, 409));

        List<Loan> persistedLoans = repositoryLoan.findAll();
        long persistedReturns = persistedLoans.stream().filter(Loan::isReturned).count();
        int copiesReturned = persistedLoans.stream()
                .filter(Loan::isReturned)
                .mapToInt(Loan::getStock)
                .sum();
        int availableCopies = repositoryBook.findById(book.getId()).orElseThrow().getAvailableCopies();

        assertThat(persistedReturns).isEqualTo(successfulReturns);
        assertThat(availableCopies).isGreaterThanOrEqualTo(0).isEqualTo(copiesReturned);
    }

    @Test
    void failedMultipleLoanRequestLeavesEveryBookStockUnchanged() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "multiple-loan-rollback");
        Book availableBook = createBook("rollback-available-book", 5);
        Book unavailableBook = createBook("rollback-unavailable-book", 0);

        MvcResult result = mockMvc.perform(post("/loans/multipleLoan")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookIds": [
                                  {"bookId": %d, "stock": 1},
                                  {"bookId": %d, "stock": 1}
                                ]}
                                """.formatted(availableBook.getId(), unavailableBook.getId())))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(400);
        assertThat(repositoryBook.findById(availableBook.getId()).orElseThrow().getAvailableCopies()).isEqualTo(5);
        assertThat(repositoryBook.findById(unavailableBook.getId()).orElseThrow().getAvailableCopies()).isZero();
        assertThat(repositoryLoan.count()).isZero();
    }

    private <T> List<T> runTogether(int taskCount, ConcurrentAction<T> action) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(taskCount);
        CountDownLatch ready = new CountDownLatch(taskCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<T>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < taskCount; i++) {
                int index = i;
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting for concurrent start");
                    }
                    return action.run(index);
                }));
            }

            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            List<T> results = new ArrayList<>();
            for (Future<T> future : futures) {
                results.add(future.get(30, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    private Book createBook(String title, int availableCopies) {
        Author author = repositoryAuthor.save(Author.builder()
                .name("author-" + title)
                .nationality("test")
                .biography("integration test author")
                .build());
        return repositoryBook.save(Book.builder()
                .title(title)
                .author(author)
                .editorial("test publisher")
                .gender(Genre.FICTION)
                .totalCopies(10)
                .availableCopies(availableCopies)
                .yearOfPublication(2020)
                .build());
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private record HttpResult(int status, String body) {
        private HttpResult(MvcResult result) throws Exception {
            this(result.getResponse().getStatus(), result.getResponse().getContentAsString());
        }
    }

    @FunctionalInterface
    private interface ConcurrentAction<T> {
        T run(int index) throws Exception;
    }
}
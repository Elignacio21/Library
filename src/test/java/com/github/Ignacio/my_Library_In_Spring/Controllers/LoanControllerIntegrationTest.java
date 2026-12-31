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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoanControllerIntegrationTest {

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
        repositoryLoan.deleteAll();
        repositoryBook.deleteAll();
        repositoryAuthor.deleteAll();
        repositoryUser.deleteAll();
        tokenHelper = new JwtTestTokenHelper(repositoryUser, userDetailsService, jwtUtils);
    }

    @Test
    void usesAuthenticatedUserForSingleAndMultipleLoanCreation() throws Exception {
        String ownerToken = tokenHelper.issueToken(Role.ROLE_USER, "loan-owner");
        User owner = userByEmail("integration-role_user-loan-owner@example.com");
        Book singleBook = createBook("single-loan-book");
        Book multipleBook = createBook("multiple-loan-book");

        mockMvc.perform(post("/loans")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId": %d, "stock": 1}
                                """.formatted(singleBook.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.id").value(owner.getId()));

        mockMvc.perform(post("/loans/multipleLoan")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookIds": [{"bookId": %d, "stock": 1}]}
                                """.formatted(multipleBook.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].user.id").value(owner.getId()));
    }

    @Test
    void rollsBackAllLoansAndStockChangesWhenLaterBookIsOutOfStock() throws Exception {
        String ownerToken = tokenHelper.issueToken(Role.ROLE_USER, "rollback-owner");
        Book firstBook = createBook("rollback-first-book");
        Book outOfStockBook = createBook("rollback-out-of-stock-book");
        outOfStockBook.setAvailableCopies(0);
        repositoryBook.save(outOfStockBook);

        mockMvc.perform(post("/loans/multipleLoan")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookIds": [
                                  {"bookId": %d, "stock": 1},
                                  {"bookId": %d, "stock": 1}
                                ]}
                                """.formatted(firstBook.getId(), outOfStockBook.getId())))
                .andExpect(status().isBadRequest());

        assertThat(repositoryBook.findById(firstBook.getId()).orElseThrow().getAvailableCopies())
                .isEqualTo(5);
        assertThat(repositoryLoan.count()).isZero();
    }

    @Test
    void ownerCanReadAndReturnOwnLoans() throws Exception {
        String ownerToken = tokenHelper.issueToken(Role.ROLE_USER, "loan-owner");
        User owner = userByEmail("integration-role_user-loan-owner@example.com");
        Loan singleLoan = createLoan(owner);
        Loan multipleLoan = createLoan(owner);

        mockMvc.perform(get("/loans/{id}", singleLoan.getId())
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(singleLoan.getId()));

        mockMvc.perform(get("/loans/getLoansByUserId/{id}", owner.getId())
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].user.id").value(owner.getId()));

        mockMvc.perform(patch("/loans/{id}", singleLoan.getId())
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returned").value(true));

        mockMvc.perform(patch("/loans/returnMultipleLoans")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[" + multipleLoan.getId() + "]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].returned").value(true));
    }

    @Test
    void returnsEmptyArrayWhenUserHasNoLoans() throws Exception {
        String ownerToken = tokenHelper.issueToken(Role.ROLE_USER, "loan-owner");
        User owner = userByEmail("integration-role_user-loan-owner@example.com");

        mockMvc.perform(get("/loans/getLoansByUserId/{id}", owner.getId())
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().json("[]"));
    }

    @Test
    void returnsNotFoundWhenUserIdForLoanListDoesNotExist() throws Exception {
        String adminToken = tokenHelper.issueToken(Role.ROLE_ADMIN, "loan-admin");

        mockMvc.perform(get("/loans/getLoansByUserId/{id}", -1L)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deniesDifferentUserAccessToLoanReadById() throws Exception {
        User owner = createUser("read-owner", "read-owner@example.com", Role.ROLE_USER);
        String otherToken = tokenHelper.issueToken(Role.ROLE_USER, "read-other");
        Loan loan = createLoan(owner);

        mockMvc.perform(get("/loans/{id}", loan.getId())
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.path").value("/loans/" + loan.getId()));
    }

    @Test
    void deniesDifferentUserAccessToAnotherUsersLoanList() throws Exception {
        User owner = createUser("list-owner", "list-owner@example.com", Role.ROLE_USER);
        String otherToken = tokenHelper.issueToken(Role.ROLE_USER, "list-other");
        createLoan(owner);

        mockMvc.perform(get("/loans/getLoansByUserId/{id}", owner.getId())
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.path").value("/loans/getLoansByUserId/" + owner.getId()));
    }

    @Test
    void deniesDifferentUserReturningAnotherUsersLoan() throws Exception {
        User owner = createUser("return-owner", "return-owner@example.com", Role.ROLE_USER);
        String otherToken = tokenHelper.issueToken(Role.ROLE_USER, "return-other");
        Loan loan = createLoan(owner);

        mockMvc.perform(patch("/loans/{id}", loan.getId())
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("UNAUTHORIZED"));

        assertThat(repositoryLoan.findById(loan.getId()).orElseThrow().isReturned()).isFalse();
    }

    @Test
    void deniesDifferentUserReturningAnotherUsersLoansInBulk() throws Exception {
        User owner = createUser("bulk-owner", "bulk-owner@example.com", Role.ROLE_USER);
        String otherToken = tokenHelper.issueToken(Role.ROLE_USER, "bulk-other");
        Loan loan = createLoan(owner);

        mockMvc.perform(patch("/loans/returnMultipleLoans")
                        .header("Authorization", bearer(otherToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[" + loan.getId() + "]"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("UNAUTHORIZED"));

        assertThat(repositoryLoan.findById(loan.getId()).orElseThrow().isReturned()).isFalse();
    }

    @Test
    void adminCanReadAndReturnAnotherUsersLoan() throws Exception {
        User owner = createUser("admin-owner", "admin-owner@example.com", Role.ROLE_USER);
        String adminToken = tokenHelper.issueToken(Role.ROLE_ADMIN, "loan-admin");
        Loan loan = createLoan(owner);
        Loan multipleLoan = createLoan(owner);

        mockMvc.perform(get("/loans/{id}", loan.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(loan.getId()))
                .andExpect(jsonPath("$.dueDate").isNotEmpty());

        mockMvc.perform(get("/loans/getLoansByUserId/{id}", owner.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].user.id").value(owner.getId()));

        mockMvc.perform(patch("/loans/{id}", loan.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returned").value(true))
                .andExpect(jsonPath("$.returnedAt").isNotEmpty());

        mockMvc.perform(patch("/loans/returnMultipleLoans")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[" + multipleLoan.getId() + "]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].returned").value(true))
                .andExpect(jsonPath("$[0].returnedAt").isNotEmpty());
    }

    @Test
    void returnsApiErrorForValidationFailure() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "invalid-user", "password": "secret123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.type").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/users"))
                .andExpect(jsonPath("$.time").exists())
                .andExpect(jsonPath("$.details[0].field").value("email"));
    }

    @Test
    void preventsUserFromRequestingAnotherUserIdEvenWhenItDoesNotExist() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "not-found");

        mockMvc.perform(get("/users/987654321")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("FORBIDDEN"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/users/987654321"))
                .andExpect(jsonPath("$.time").exists());
    }

    @Test
    void returnsApiErrorForConflictingRegistration() throws Exception {
        createUser("existing-user", "existing-user@example.com", Role.ROLE_USER);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "existing-user", "email": "new@example.com", "password": "secret123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.type").value("CONFLICT"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/users"))
                .andExpect(jsonPath("$.time").exists());
    }

    private User createUser(String name, String email, Role role) {
        return repositoryUser.save(User.builder()
                .name(name)
                .email(email)
                .password("integration-password")
                .roles(List.of(role))
                .isPenalized(false)
                .build());
    }

    private User userByEmail(String email) {
        return repositoryUser.findByEmail(email).orElseThrow();
    }

    private Book createBook(String title) {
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
                .totalCopies(5)
                .availableCopies(5)
                .yearOfPublication(2020)
                .build());
    }

    private Loan createLoan(User owner) {
        Book book = createBook("loan-" + owner.getName());
        book.setAvailableCopies(4);
        repositoryBook.save(book);
        return repositoryLoan.save(Loan.builder()
                .book(book)
                .user(owner)
                .stock(1)
                .dueDate(LocalDateTime.now().plusDays(10))
                .returned(false)
                .build());
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}

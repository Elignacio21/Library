package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.Loan;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.JwtUtils;
import com.github.Ignacio.my_Library_In_Spring.Security.JwtTestTokenHelper;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryLoan repositoryLoan;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private JwtTestTokenHelper tokenHelper;

    @BeforeEach
    void setUp() {
        repositoryLoan.deleteAll();
        repositoryUser.deleteAll();
        tokenHelper = new JwtTestTokenHelper(repositoryUser, userDetailsService, jwtUtils);
    }

    @Test
    void rejectsAdminEndpointWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void returnsEmptyArraysWhenUserListsHaveNoResults() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        mockMvc.perform(get("/users/isPenalized"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        mockMvc.perform(get("/users/isNotPenalized"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void rejectsUserRoleFromAdminEndpoint() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER);

        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowsAuthenticatedUsersToReadBooksButNotModifyThem() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER);

        mockMvc.perform(get("/books")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/books/1")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsBookReadsWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void preventsUserFromPatchingAnotherUser() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "caller");
        User target = repositoryUser.save(User.builder()
                .name("patch-target")
                .email("patch-target@example.com")
                .password("integration-password")
                .roles(List.of(Role.ROLE_USER))
                .isPenalized(false)
                .build());

        mockMvc.perform(patch("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "changed-by-caller"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("FORBIDDEN"));

        Assertions.assertThat(repositoryUser.findById(target.getId()).orElseThrow().getName())
                .isEqualTo("patch-target");
    }

    @Test
    void preventsUserFromReadingOrUpdatingAnotherUser() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "caller");
        User target = repositoryUser.save(User.builder()
                .name("protected-target")
                .email("protected-target@example.com")
                .password("integration-password")
                .roles(List.of(Role.ROLE_USER))
                .isPenalized(false)
                .build());

        mockMvc.perform(get("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("FORBIDDEN"));

        mockMvc.perform(put("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "hijacked", "email": "hijacked@example.com", "password": "new-password"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("FORBIDDEN"));

        Assertions.assertThat(repositoryUser.findById(target.getId()).orElseThrow().getName())
                .isEqualTo("protected-target");
    }

    @Test
    void allowsUserToReadAndUpdateTheirOwnAccount() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "owner");
        User owner = repositoryUser.findByEmail("integration-role_user-owner@example.com").orElseThrow();

        mockMvc.perform(get("/users/{id}", owner.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/users/{id}", owner.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "patched-owner"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/users/{id}", owner.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "updated-owner", "email": "integration-role_user-owner@example.com", "password": "updated-password"}
                                """))
                .andExpect(status().isOk());

        User updatedOwner = repositoryUser.findById(owner.getId()).orElseThrow();
        Assertions.assertThat(updatedOwner.getName()).isEqualTo("updated-owner");
        Assertions.assertThat(passwordEncoder.matches("updated-password", updatedOwner.getPassword())).isTrue();
    }

    @Test
    void allowsAdminToReadAndChangeAnotherUsersPassword() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_ADMIN, "admin");
        User target = repositoryUser.save(User.builder()
                .name("admin-target")
                .email("admin-target@example.com")
                .password("integration-password")
                .roles(List.of(Role.ROLE_USER))
                .isPenalized(false)
                .build());

        mockMvc.perform(get("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(put("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "admin-updated-target", "email": "admin-target@example.com", "password": "admin-changed-password"}
                                """))
                .andExpect(status().isOk());

        User updatedTarget = repositoryUser.findById(target.getId()).orElseThrow();
        Assertions.assertThat(updatedTarget.getName()).isEqualTo("admin-updated-target");
        Assertions.assertThat(passwordEncoder.matches("admin-changed-password", updatedTarget.getPassword())).isTrue();
    }

    @Test
    void preventsDeletingUserWithLoans() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_ADMIN, "deleter");
        User target = repositoryUser.save(User.builder()
                .name("user-with-loan")
                .email("user-with-loan@example.com")
                .password("integration-password")
                .roles(List.of(Role.ROLE_USER))
                .isPenalized(false)
                .build());
        repositoryLoan.save(Loan.builder()
                .user(target)
                .stock(1)
                .build());

        mockMvc.perform(delete("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.type").value("CONFLICT"));

        Assertions.assertThat(repositoryUser.existsById(target.getId())).isTrue();
    }
}

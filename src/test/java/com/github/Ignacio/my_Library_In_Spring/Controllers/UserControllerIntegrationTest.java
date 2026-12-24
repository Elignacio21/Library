package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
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
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
    void rejectsUserRoleFromAdminEndpoint() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER);

        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void preventsUserFromPatchingAnotherUser() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "caller");
        User target = saveUser("patch-target", "patch-target@example.com");

        mockMvc.perform(patch("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "changed-by-caller"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("FORBIDDEN"))
                .andExpect(jsonPath("$.code").value(403));

        Assertions.assertThat(repositoryUser.findById(target.getId()).orElseThrow().getName())
                .isEqualTo("patch-target");
    }

    @Test
    void preventsUserFromReadingAnotherUsersProfile() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "reader");
        User target = saveUser("read-target", "read-target@example.com");

        mockMvc.perform(get("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("FORBIDDEN"))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void preventsUserFromPuttingAnotherUsersProfile() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "put-caller");
        User target = saveUser("put-target", "put-target@example.com");

        mockMvc.perform(put("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "changed-by-caller", "email": "changed@example.com", "password": "newpass123"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("FORBIDDEN"))
                .andExpect(jsonPath("$.code").value(403));

        Assertions.assertThat(repositoryUser.findById(target.getId()).orElseThrow().getName())
                .isEqualTo("put-target");
    }

    @Test
    void allowsUserToReadAndUpdateTheirOwnProfile() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_USER, "owner");
        User owner = tokenUser(Role.ROLE_USER, "owner");

        mockMvc.perform(get("/users/{id}", owner.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/users/{id}", owner.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "owner-updated"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/users/{id}", owner.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "owner-replaced", "email": "integration-role_user-owner@example.com", "password": "newpass123"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void allowsAdminToReadAndUpdateAnotherUsersProfile() throws Exception {
        String token = tokenHelper.issueToken(Role.ROLE_ADMIN, "profile-admin");
        User target = saveUser("admin-target", "admin-target@example.com");

        mockMvc.perform(get("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"password": "adminpatch123"}
                                """))
                .andExpect(status().isOk());
        Assertions.assertThat(passwordEncoder.matches(
                        "adminpatch123",
                        repositoryUser.findById(target.getId()).orElseThrow().getPassword()))
                .isTrue();

        mockMvc.perform(put("/users/{id}", target.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"username": "admin-replaced", "email": "admin-replaced@example.com", "password": "adminput123"}
                                """))
                .andExpect(status().isOk());
        Assertions.assertThat(passwordEncoder.matches(
                        "adminput123",
                        repositoryUser.findById(target.getId()).orElseThrow().getPassword()))
                .isTrue();
    }

    private User saveUser(String name, String email) {
        return repositoryUser.save(User.builder()
                .name(name)
                .email(email)
                .password("integration-password")
                .roles(List.of(Role.ROLE_USER))
                .isPenalized(false)
                .build());
    }

    private User tokenUser(Role role, String account) {
        String email = "integration-" + role.name().toLowerCase() + "-" + account + "@example.com";
        return repositoryUser.findByEmail(email).orElseThrow();
    }
}

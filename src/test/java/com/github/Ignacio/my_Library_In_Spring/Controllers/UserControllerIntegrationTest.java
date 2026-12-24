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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
                .andExpect(jsonPath("$.type").value("UNAUTHORIZED"));

        Assertions.assertThat(repositoryUser.findById(target.getId()).orElseThrow().getName())
                .isEqualTo("patch-target");
    }
}

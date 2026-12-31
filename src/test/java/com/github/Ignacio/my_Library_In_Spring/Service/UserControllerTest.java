package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.Controllers.UserController;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.GlobalExceptionHandler;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService service;

    @Mock
    private LoanService loanService;

    @InjectMocks
    private UserController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void rejectsRegistrationWhenEmailIsMissing() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "leo", "password": "secret123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("email"));

        verifyNoInteractions(service);
    }

    @Test
    void rejectsRegistrationWhenEmailIsInvalid() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "leo", "email": "not-an-email", "password": "secret123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("email"));

        verifyNoInteractions(service);
    }

    @Test
    void createsUserWithCreatedStatus() throws Exception {
        when(service.post(any())).thenReturn(UserPublicResponse.builder()
                .id(1L)
                .username("leo")
                .build());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "leo", "email": "leo@example.com", "password": "secret123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void returnsConflictWhenEmailAlreadyExists() throws Exception {
        when(service.post(any())).thenThrow(new ConflictException("Email 'leo@example.com' is already in use"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "leo", "email": "leo@example.com", "password": "secret123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("CONFLICT"));

        verify(service).post(any());
    }

    @Test
    void returnsConflictWhenDatabaseRejectsDuplicateEmail() throws Exception {
        when(service.post(any())).thenThrow(new DataIntegrityViolationException("duplicate email"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "leo", "email": "leo@example.com", "password": "secret123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("A database integrity constraint was violated"));
    }

    @Test
    void returnsGenericServerErrorWhenServiceThrowsUnexpectedException() throws Exception {
        when(service.post(any())).thenThrow(new RuntimeException("sensitive database details"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "leo", "email": "leo@example.com", "password": "secret123"}
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.type").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(content().string(not(containsString("sensitive database details"))));
    }

    @Test
    void returnsForbiddenWhenServiceThrowsAccessDeniedException() throws Exception {
        when(service.post(any())).thenThrow(new AccessDeniedException("not allowed"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "leo", "email": "leo@example.com", "password": "secret123"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.type").value("FORBIDDEN"));
    }

    @Test
    void returnsConflictWhenDeletingUserWithLoans() throws Exception {
        when(service.deleteUserById(1L)).thenThrow(
                new ConflictException("User with id: 1 has associated loans and cannot be deleted"));

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.type").value("CONFLICT"));
    }
}
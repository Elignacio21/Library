package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.Controllers.AuthController;
import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.GlobalExceptionHandler;
import com.github.Ignacio.my_Library_In_Spring.Security.CustomerUserDetails;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.springframework.http.MediaType;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    AuthenticationManager manager;
    @Mock
    JwtUtils utils;
    @InjectMocks
    AuthController controller;

    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returns400WhenEmailIsBlank() throws Exception {
        mockMvc.perform(post("/signing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "", "password": "secret"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.details[0].field").value("email"))
                .andExpect(jsonPath("$.details[0].errorCode").value("NotBlank"));

        verifyNoInteractions(manager);
    }

    @Test
    void returns400WhenPasswordIsBlank() throws Exception {
        mockMvc.perform(post("/signing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "leo@example.com", "password": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.details[0].field").value("password"))
                .andExpect(jsonPath("$.details[0].errorCode").value("NotBlank"));

        verifyNoInteractions(manager);
    }

    @Test
    void returns401ApiErrorWhenCredentialsAreInvalid() throws Exception {
        when(manager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/signing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "leo@example.com", "password": "wrong-password"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.type").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"))
                .andExpect(jsonPath("$.path").value("/signing"));
    }

    @Test
    void authenticatesUsingEmail() throws Exception {
        String email = "leo@example.com";
        CustomerUserDetails details = new CustomerUserDetails(User.builder()
                .name("leo")
                .email(email)
                .password("encoded-password")
                .roles(List.of(Role.ROLE_USER))
                .build());
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(details);
        when(manager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(utils.generateTokenByName(details)).thenReturn("jwt-token");

        mockMvc.perform(post("/signing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "leo@example.com", "password": "secret123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(email))
                .andExpect(jsonPath("$.token").value("jwt-token"));

        ArgumentCaptor<Authentication> authenticationCaptor = ArgumentCaptor.forClass(Authentication.class);
        verify(manager).authenticate(authenticationCaptor.capture());
        assertThat(authenticationCaptor.getValue().getPrincipal()).isEqualTo(email);
        assertThat(authenticationCaptor.getValue().getCredentials()).isEqualTo("secret123");
    }
}
package com.github.Ignacio.my_Library_In_Spring;

import com.github.Ignacio.my_Library_In_Spring.Controllers.AuthController;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.LoginRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserResponse;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.AuthEntryPointJwt;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.AuthTokenFilter;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.JwtUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(OutputCaptureExtension.class)
class TokenNotLoggedTest {

    private static final String JWT_SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
    private static final String USERNAME = "token-test-user";
    private static final String PASSWORD = "secure-password";

    private final Logger rootLogger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
    private Level originalLogLevel;
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        originalLogLevel = rootLogger.getLevel();
        rootLogger.setLevel(Level.TRACE);

        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 60_000L);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        rootLogger.setLevel(originalLogLevel);
    }

    @Test
    void authenticatedRequestWithValidToken_doesNotLogToken(CapturedOutput output) throws Exception {
        UserDetails userDetails = userDetails();
        String token = jwtUtils.generateTokenByName(userDetails);
        AuthTokenFilter filter = authTokenFilter(username -> userDetails);
        MockHttpServletRequest request = requestWithToken(token);

        filter.doFilter(request, new MockHttpServletResponse(), (servletRequest, servletResponse) -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            assertThat(authentication).isNotNull();
            assertThat(authentication.getName()).isEqualTo(USERNAME);
        });

        assertThat(output.toString()).doesNotContain(token);
    }

    @Test
    void signing_doesNotLogGeneratedToken(CapturedOutput output) throws Exception {
        UserDetails userDetails = userDetails();
        AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);

        AuthController controller = new AuthController();
        ReflectionTestUtils.setField(controller, "manager", authenticationManager);
        ReflectionTestUtils.setField(controller, "utils", jwtUtils);

        var response = controller.singIn(new LoginRequest(USERNAME, PASSWORD));

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        String token = response.getBody().getToken();

        assertThat(token).isNotBlank();
        assertThat(output.toString()).doesNotContain(token);
    }

    @Test
    void requestWithInvalidToken_doesNotLogToken(CapturedOutput output) throws Exception {
        String token = "invalid-token-canary-should-never-be-logged";
        AuthTokenFilter filter = authTokenFilter(username -> {
            throw new AssertionError("An invalid token must not load a user");
        });
        MockHttpServletRequest request = requestWithToken(token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            throw new AssertionError("An invalid token must not continue through the filter chain");
        });

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(output.toString()).doesNotContain(token);
    }

    private AuthTokenFilter authTokenFilter(UserDetailsService userDetailsService) {
        AuthTokenFilter filter = new AuthTokenFilter();
        ReflectionTestUtils.setField(filter, "utils", jwtUtils);
        ReflectionTestUtils.setField(filter, "userDetailsService", userDetailsService);
        ReflectionTestUtils.setField(filter, "unauthorizedHandler", new AuthEntryPointJwt());
        return filter;
    }

    private MockHttpServletRequest requestWithToken(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/books");
        request.addHeader("Authorization", "Bearer " + token);
        return request;
    }

    private UserDetails userDetails() {
        return User.withUsername(USERNAME)
                .password(PASSWORD)
                .roles("USER")
                .build();
    }
}
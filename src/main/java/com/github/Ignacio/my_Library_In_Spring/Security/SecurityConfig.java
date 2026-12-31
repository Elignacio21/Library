package com.github.Ignacio.my_Library_In_Spring.Security;

import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.AuthEntryPointJwt;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.AuthTokenFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration class for setting up authentication and authorization.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthEntryPointJwt unauthorized;
    private final AuthTokenFilter authTokenFilter;

    /**
     * Configures the security filter chain for HTTP requests.
     *
     * @param http the HttpSecurity object to configure
     * @param environment the active Spring environment
     * @return the configured SecurityFilterChain
     * @throws Exception if an error occurs during configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, Environment environment) throws Exception {
        http.authorizeHttpRequests(request -> {
            if (environment.acceptsProfiles(Profiles.of("dev"))) {
                request.requestMatchers("/v3/api-docs", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                        .permitAll();
            }
            request
                .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/favicon.ico").permitAll()
                // Public
                .requestMatchers("/signing").permitAll()
                .requestMatchers(HttpMethod.POST, "/users").permitAll()

                // Authenticated users can read the catalog; only admins can modify it
                .requestMatchers("/books/**", "/authors/**").access((authentication, context) -> {
                    var auth = authentication.get();
                    boolean isAdmin = auth.getAuthorities().stream()
                            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
                    boolean isAuthenticatedUser = auth.isAuthenticated()
                            && !(auth instanceof AnonymousAuthenticationToken);
                    boolean isReadRequest = HttpMethod.GET.matches(context.getRequest().getMethod());
                    return new AuthorizationDecision(isAdmin || (isAuthenticatedUser && isReadRequest));
                })
                .requestMatchers(HttpMethod.GET, "/users", "/users/isPenalized", "/users/isNotPenalized")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/users/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/users/penalize/*").hasRole("ADMIN")

                // Everything else (loans, GET /users/{id}, ...)
                .anyRequest().authenticated();
        });

        http.csrf(AbstractHttpConfigurer::disable);
        http.sessionManagement(session->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.exceptionHandling(handing ->
                handing.authenticationEntryPoint(unauthorized));

        http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * Provides the password encoder used for user credentials.
     *
     * @return the password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }


    /**
     * Exposes the authentication manager configured by Spring Security.
     *
     * @param configuration the authentication configuration
     * @return the configured AuthenticationManager
     * @throws Exception if an error occurs during configuration
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
        return configuration.getAuthenticationManager();
    }
}

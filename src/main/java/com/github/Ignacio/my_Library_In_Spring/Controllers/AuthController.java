package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserResponse;
import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Controller responsible for handling authentication requests.
 */
@RestController
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager manager;

    @Autowired
    private JwtUtils utils;

    /**
     * Handles user sign-in requests.
     *
     * @param request the user authentication request containing username and password
     * @return ResponseEntity containing the authentication response or error message
     */
    @PostMapping("/signing")
    public ResponseEntity<?> singIn(@RequestBody UserRequest request){
        logger.info("Authentication attempt for user: {}", request.getUsername());

        Authentication authentication ;

        try{
           authentication = manager.authenticate( new UsernamePasswordAuthenticationToken(
                   request.getUsername()
                   ,request.getPassword()));
        }catch (AuthenticationException e){
            logger.warn("Authentication failed for user: {}", request.getUsername());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        logger.info("User '{}' authenticated successfully", request.getUsername());

        UserDetails details = (UserDetails) authentication.getPrincipal();
        String token = utils.generateTokenByName(details);
        List<Role> roles = details.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(Role::valueOf)
                .toList();
        logger.debug("Generated JWT token for user '{}', with roles: {}", details.getUsername(), roles);
        UserResponse response = UserResponse.builder().username(details.getUsername())
                .token(token)
                .roles(roles)
                .build();
        logger.info("Authentication response prepared successfully for user '{}'", details.getUsername());

        return ResponseEntity.ok(response);
    }
}

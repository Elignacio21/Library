package com.github.Ignacio.my_Library_In_Spring.Security;

import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.JwtUtils;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public final class JwtTestTokenHelper {

    private final RepositoryUser repositoryUser;
    private final UserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;

    public JwtTestTokenHelper(RepositoryUser repositoryUser,
                              UserDetailsService userDetailsService,
                              JwtUtils jwtUtils) {
        this.repositoryUser = repositoryUser;
        this.userDetailsService = userDetailsService;
        this.jwtUtils = jwtUtils;
    }

    public String issueToken(Role role) {
        return issueToken(role, "default");
    }

    public String issueToken(Role role, String account) {
        String identity = "integration-" + role.name().toLowerCase() + "-" + account;
        String email = identity + "@example.com";
        String name = identity;

        repositoryUser.findByEmail(email).orElseGet(() -> repositoryUser.save(User.builder()
                .name(name)
                .email(email)
                .password("integration-password")
                .roles(List.of(role))
                .isPenalized(false)
                .build()));

        return jwtUtils.generateTokenByName(userDetailsService.loadUserByUsername(email));
    }
}

package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates the administrator on startup, but only if ADMIN_USERNAME,
 * ADMIN_EMAIL and ADMIN_PASSWORD are all defined. Otherwise the application
 * starts without an administrator.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RepositoryUser repositoryUser;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Override
    public void run(String... args) {
        String adminUsername = environment.getProperty("app.admin.username", "");
        String adminEmail = environment.getProperty("app.admin.email", "");
        String adminPassword = environment.getProperty("app.admin.password", "");

        if (adminUsername.isBlank() || adminEmail.isBlank() || adminPassword.isBlank()) {
            log.info("ADMIN_USERNAME, ADMIN_EMAIL and ADMIN_PASSWORD are not all defined: "
                    + "no administrator will be created.");
            return;
        }

        if (repositoryUser.findUserByName(adminUsername).isPresent()) {
            log.info("Administrator '{}' already exists, nothing to do.", adminUsername);
            return;
        }

        List<Role> roles = new ArrayList<>();
        roles.add(Role.ROLE_ADMIN);
        roles.add(Role.ROLE_USER);

        User admin = User.builder()
                .name(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .roles(roles)
                .email(adminEmail)
                .isPenalized(false)
                .build();
        repositoryUser.save(admin);
        log.info("Administrator '{}' successfully created.", adminUsername);
    }
}
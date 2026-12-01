package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
/**
 * DataInitializer is a component that runs on application startup to initialize
 * default data in the database, such as creating an administrator user if it
 * does not already exist.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryBook repositoryBook;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * This method is executed on application startup. It checks if an
     * administrator user exists in the database, and if not, it creates one
     * with predefined credentials.
     *
     * @param args command line arguments
     * @throws Exception if an error occurs during execution
     */
    @Override
    public void run(String... args) throws Exception {

        if (repositoryUser.findUserByName("admin").isEmpty()) {
            List<Role> rol = new ArrayList<>();
            rol.add(Role.ROLE_ADMIN);
            rol.add(Role.ROLE_USER);
            User admin = User.builder()
                    .name("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .roles(rol)
                    .email("admin@library.com")
                    .isPenalized(false)
                    .build();
            repositoryUser.save(admin);
            System.out.println("--> Administrator user successfully created.");
        }


    }
}
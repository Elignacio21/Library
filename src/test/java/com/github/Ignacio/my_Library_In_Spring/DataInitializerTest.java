package com.github.Ignacio.my_Library_In_Spring;

import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import com.github.Ignacio.my_Library_In_Spring.Service.DataInitializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    RepositoryUser repositoryUser;
    @Mock
    PasswordEncoder passwordEncoder;

    private DataInitializer initializer(String user, String email, String pass) {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("app.admin.username", user)
                .withProperty("app.admin.email", email)
                .withProperty("app.admin.password", pass);
        return new DataInitializer(repositoryUser, passwordEncoder, environment);
    }

    @Test
    void createsAdminWhenAllPropertiesAreDefined() throws Exception {
        when(repositoryUser.findUserByName("root")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("s3cret")).thenReturn("hashed");

        initializer("root", "root@example.com", "s3cret").run();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repositoryUser).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("root", saved.getName());
        assertEquals("root@example.com", saved.getEmail());
        assertEquals("hashed", saved.getPassword());   // guardada hasheada, no en claro
        assertTrue(saved.getRoles().contains(Role.ROLE_ADMIN));
    }

    @ParameterizedTest
    @CsvSource({
            "'', root@example.com, s3cret",
            "root, '', s3cret",
            "root, root@example.com, ''",
            "'', '', ''"
    })
    void doesNotCreateAdminWhenAnyPropertyIsBlank(String user, String email, String pass)
            throws Exception {
        initializer(user, email, pass).run();

        verifyNoInteractions(repositoryUser);
    }

    @Test
    void doesNotCreateAdminWhenItAlreadyExists() throws Exception {
        when(repositoryUser.findUserByName("root")).thenReturn(Optional.of(new User()));

        initializer("root", "root@example.com", "s3cret").run();

        verify(repositoryUser, never()).save(any());
    }
}
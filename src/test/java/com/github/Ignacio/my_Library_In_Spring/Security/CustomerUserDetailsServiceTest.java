package com.github.Ignacio.my_Library_In_Spring.Security;

import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class CustomerUserDetailsServiceTest {

    @Mock
    private RepositoryUser repositoryUser;

    @InjectMocks
    private CustomerUserDetailsService underTest;

    @Test
    void loadsUserByEmailAndUsesEmailAsAuthenticationIdentifier() {
        String email = "leo@example.com";
        User user = User.builder()
                .name("leo")
                .email(email)
                .password("encoded-password")
                .roles(List.of(Role.ROLE_USER))
                .build();
        when(repositoryUser.findByEmail(email)).thenReturn(Optional.of(user));

        UserDetails result = underTest.loadUserByUsername(email);

        assertThat(result.getUsername()).isEqualTo(email);
        verify(repositoryUser).findByEmail(email);
        verify(repositoryUser, never()).findUserByName(anyString());
    }

    @Test
    void doesNotFallBackToLookupByName() {
        when(repositoryUser.findByEmail("leo")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> underTest.loadUserByUsername("leo"))
                .isInstanceOf(UsernameNotFoundException.class);

        verify(repositoryUser).findByEmail("leo");
        verify(repositoryUser, never()).findUserByName(anyString());
    }
}
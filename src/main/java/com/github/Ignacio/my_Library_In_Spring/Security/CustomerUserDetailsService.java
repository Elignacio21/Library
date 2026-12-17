package com.github.Ignacio.my_Library_In_Spring.Security;

import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
/**
 * Service to load user details for authentication.
 */
public class CustomerUserDetailsService implements UserDetailsService {

    private final RepositoryUser repositoryUser;

    public CustomerUserDetailsService(RepositoryUser repositoryUser) {
        this.repositoryUser = repositoryUser;
    }

    /**
     * Loads the user details by username (email in this case).
     * @param username The username (email) of the user to load.
     * @return UserDetails object containing user information.
     * @throws UsernameNotFoundException if the user is not found.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = repositoryUser.findByEmail(username)
                .or(() -> repositoryUser.findUserByName(username))
                .orElseThrow(() -> new UsernameNotFoundException("user not found with Username: " + username));
        return new CustomerUserDetails(user);
    }
}


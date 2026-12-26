package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.Mapper;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.ConflictException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.UnauthorizedUserException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import com.github.Ignacio.my_Library_In_Spring.Service.interfaces.UserServiceInterface;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service class for managing user-related operations.
 */
@Service
public class UserService implements UserServiceInterface {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryLoan repositoryLoan;

    @Autowired
    private Mapper mapper;


    /**
     * Retrieves a user by their ID.
     *
     * @param id The ID of the user to retrieve.
     * @return A UserPublicResponse object representing the user.
     * @throws NotFoundException if the user with the specified ID is not found.
     */
    @Override
    public UserPublicResponse getUserById(Long id) {
        logger.info("Fetching user with ID {}", id);

        User user = repositoryUser.findById(id)
                .orElseThrow(() -> {
                    logger.error("User with ID {} not found", id);
                    return new NotFoundException("User with id " + id + " not found");
                });

        logger.debug("User with ID {} retrieved successfully", id);
        return mapper.toUserPublicResponse(user);
    }

    /**
     * Retrieves all users from the database.
     *
     * @return A list of UserPublicResponse objects representing all users.
     * @throws NotFoundException if no users are found in the database.
     */
    @Override
    public List<UserPublicResponse> getAllUsers() {
        logger.info("Fetching all users");

        List<User> list = repositoryUser.findAll();

        if (list.isEmpty()) {
            logger.warn("No users found in the database");
            throw new NotFoundException("List of users is empty");
        }

        logger.debug("Fetched {} users from database", list.size());
        return list.stream().map(mapper::toUserPublicResponse).toList();
    }

    /**
     * Creates a new user based on the provided UserRequest input.
     *
     * @param input The UserRequest object containing user details.
     * @return A UserPublicResponse object representing the created user.
     */
    @Override
    public UserPublicResponse post(UserRequest input) {
        ensureUsernameIsFree(input.getUsername(), null);
        ensureEmailIsFree(input.getEmail(), null);

        logger.info("Creating new user with username '{}'", input.getUsername());

        User user = new User();
        user.setEmail(input.getEmail());
        user.setName(input.getUsername());

        String password = passwordEncoder.encode(input.getPassword());
        user.setPassword(password);

        List<Role> assignedRoles = List.of(Role.ROLE_USER);

        user.setRoles(assignedRoles);
        user.setPenalized(false);
        user.setPenalityDate(null);

        repositoryUser.save(user);

        logger.info("User '{}' created successfully with roles {}", input.getUsername(), assignedRoles);
        return mapper.toUserPublicResponse(user);
    }

    /**
     * Configures and returns a PasswordEncoder bean.
     *
     * @return A PasswordEncoder instance.
     */
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Deletes a user by their ID.
     *
     * @param id The ID of the user to delete.
     * @return true if the user was successfully deleted.
     * @throws NotFoundException if the user with the specified ID is not found.
     */
    @Override
    public boolean deleteUserById(Long id) {
        logger.info("Attempting to delete user with ID {}", id);

        return repositoryUser.findById(id).map(user -> {
            if (repositoryLoan.existsByUserId(id)) {
                throw new ConflictException("User with id: " + id + " has associated loans and cannot be deleted");
            }
            repositoryUser.delete(user);
            logger.info("User with ID {} deleted successfully", id);
            return true;
        }).orElseThrow(() -> {
            logger.error("User with ID {} not found for deletion", id);
            return new NotFoundException("User not exist");
        });
    }

    /**
     * Complete updates a user by their ID with the provided UserRequest data.
     *
     * @param id     The ID of the user to update.
     * @param update The UserRequest object containing updated user details.
     * @return A UserPublicResponse object representing the updated user.
     * @throws NotFoundException if the user with the specified ID is not found.
     */
    @Override
    public UserPublicResponse putUserById(Long id, UserRequest update) {
        ensureUsernameIsFree(update.getUsername(), id);
        ensureEmailIsFree(update.getEmail(), id);
        logger.info("Updating user with ID {}", id);

        User user = repositoryUser.findById(id).orElseThrow(() -> {
            logger.error("User with ID {} not found for update", id);
            return new NotFoundException("User not exist with id " + id);
        });

        user.setPassword(passwordEncoder.encode(update.getPassword()));
        user.setName(update.getUsername());
        user.setEmail(update.getEmail());
        repositoryUser.save(user);

        logger.info("User with ID {} updated successfully", id);
        return mapper.toUserPublicResponse(user);
    }

    /**
     * Applies a single patch update to a User entity.
     *
     * @param user  The User entity to be patched.
     * @param key   The field name to be updated.
     * @param value The new value for the specified field.
     * @throws IllegalArgumentException if the field is invalid or the value is not acceptable.
     */

    private void applyUserPatch(@Valid User user, String key, Object value) {
        switch (key) {
            case "username":
                if (value instanceof String && !((String) value).isBlank()) {
                    ensureUsernameIsFree((String) value, user.getId());
                    logger.debug("Patching username for user ID {}", user.getId());
                    user.setName((String) value);
                }
                break;
            case "password":
                if (value instanceof String password) {
                    if (password.length() >= 5) {
                        logger.debug("Patching password for user ID {}", user.getId());
                        user.setPassword(passwordEncoder.encode(password));
                    } else {
                        logger.warn("Password update rejected: too short for user ID {}", user.getId());
                        throw new IllegalArgumentException("Password must be at least 5 characters long");
                    }
                }
                break;
            default:
                logger.error("Invalid patch field '{}' for user ID {}", key, user.getId());
                throw new IllegalArgumentException("Field " + key + " not found");
        }
    }

    /**
     * Partially updates a user by their ID with the provided patch data.
     *
     * @param id     The ID of the user to patch.
     * @param update A map containing the fields to be updated and their new values.
     * @return A UserPublicResponse object representing the patched user.
     * @throws NotFoundException if the user with the specified ID is not found.
     */
    @Override
    public UserPublicResponse patchUserById(Long id, Map<String, Object> update) {
        logger.info("Patching user with ID {}", id);

        User userUpdate = repositoryUser.findById(id).map(user -> {
            update.forEach((key, value) -> applyUserPatch(user, key, value));
            return repositoryUser.save(user);
        }).orElseThrow(() -> {
            logger.error("User with ID {} not found for patching", id);
            return new NotFoundException("User with id: " + id + " not found");
        });

        logger.info("User with ID {} patched successfully", id);
        return mapper.toUserPublicResponse(userUpdate);
    }

    public UserPublicResponse patchUserById(Long id,
                                            Map<String, Object> update,
                                            String requesterEmail,
                                            boolean admin) {
        User user = repositoryUser.findById(id)
                .orElseThrow(() -> new NotFoundException("User with id: " + id + " not found"));

        if (!admin && !user.getEmail().equals(requesterEmail)) {
            throw new UnauthorizedUserException("You can only patch your own user profile");
        }

        update.forEach((key, value) -> applyUserPatch(user, key, value));
        User savedUser = repositoryUser.save(user);
        return mapper.toUserPublicResponse(savedUser);
    }

    /**
     * Retrieves all penalized users from the database.
     *
     * @return A list of UserPublicResponse objects representing penalized users.
     * @throws NotFoundException if no penalized users are found.
     */
    public List<UserPublicResponse> getUsersPenalized() {
        logger.info("Fetching all penalized users");

        List<User> list = repositoryUser.findUserByIsPenalized();

        if (list.isEmpty()) {
            logger.warn("No penalized users found");
            throw new NotFoundException("Not found Users with field 'isPenalized' = TRUE");
        }

        logger.debug("Fetched {} penalized users", list.size());
        return list.stream().map(mapper::toUserPublicResponse).toList();
    }

    /**
     * Retrieves all non-penalized users from the database.
     *
     * @return A list of UserPublicResponse objects representing non-penalized users.
     * @throws NotFoundException if no non-penalized users are found.
     */
    public List<UserPublicResponse> getUsersIsNotPenalized() {
        logger.info("Fetching all non-penalized users");

        List<User> list = repositoryUser.findUserByIsNotPenalized();

        if (list.isEmpty()) {
            logger.warn("No non-penalized users found");
            throw new NotFoundException("Not found Users with field 'isPenalized' = FALSE");
        }

        logger.debug("Fetched {} non-penalized users", list.size());
        return list.stream().map(mapper::toUserPublicResponse).toList();
    }

    private void ensureUsernameIsFree(String username, Long currentUserId) {
        repositoryUser.findUserByName(username).ifPresent(existing -> {
            if (!existing.getId().equals(currentUserId)) {
                throw new ConflictException("Username '" + username + "' is already in use");
            }
        });
    }

    private void ensureEmailIsFree(String email, Long currentUserId) {
        repositoryUser.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentUserId)) {
                throw new ConflictException("Email '" + email + "' is already in use");
            }
        });
    }
}

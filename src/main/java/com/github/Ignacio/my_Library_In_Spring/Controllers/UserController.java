package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.Service.LoanService;
import com.github.Ignacio.my_Library_In_Spring.Service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserService service;

    @Autowired
    private LoanService loanService;

    @GetMapping
    public ResponseEntity<?> getAllUsers(){
        logger.info("Requesting all users");
        List<UserPublicResponse> list = service.getAllUsers();

        if (list.isEmpty()) {
            logger.warn("No users found in database");
            return ResponseEntity.noContent().build();
        }

        logger.info("Found {} users", list.size());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        logger.info("Searching for user with ID: {}", id);
        UserPublicResponse user = service.getUserById(id);
        logger.debug("User found: {}", user.getUsername());
        return ResponseEntity.ok(user);
    }

    @GetMapping("/isPenalized")
    public ResponseEntity<List<UserPublicResponse>> getUserPenalized() {
        logger.info("Looking for penalized users");
        List<UserPublicResponse> response = service.getUsersPenalized();
        logger.debug("Found {} penalized users", response.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/isNotPenalized")
    public ResponseEntity<List<UserPublicResponse>> getUserNotPenalized() {
        logger.info("Looking for non-penalized users");
        List<UserPublicResponse> response = service.getUsersIsNotPenalized();
        logger.debug("Found {} non-penalized users", response.size());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<?> postUser(@RequestBody @Valid UserRequest request) {
        logger.info("Creating new user: {}", request.getUsername());
        UserPublicResponse user = service.post(request);
        logger.info("User created successfully - ID: {}, Name: {}", user.getId(), user.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patchUser(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        logger.info("Partially updating user ID: {} with fields: {}", id, request.keySet());
        UserPublicResponse user = service.patchUserById(id, request);
        logger.info("User ID: {} updated successfully", id);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> putUser(@PathVariable Long id, @RequestBody @Valid UserRequest request) {
        logger.info("Fully updating user ID: {}", id);
        UserPublicResponse user = service.putUserById(id, request);
        logger.info("User ID: {} fully updated", id);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id) {
        logger.info("Deleting user with ID: {}", id);
        boolean result = service.deleteUserById(id);

        if (result) {
            logger.info("User ID: {} deleted successfully", id);
        } else {
            logger.warn("User ID: {} could not be deleted (not found)", id);
        }

        return ResponseEntity.ok(result);
    }

    @PatchMapping("/penalize/{id}")
    public ResponseEntity<?> apply(@PathVariable Long id) {
        logger.info("Applying penalty to user ID: {}", id);
        LocalDateTime penaltyEnd = LocalDateTime.now().plusDays(30);
        loanService.applyPenalty(id, penaltyEnd);
        logger.info("Penalty applied to user ID: {} until {}", id, penaltyEnd);
        return ResponseEntity.ok(true);
    }
}

package com.github.Ignacio.my_Library_In_Spring.DTOs.user;

import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO for user responses.
 */
@Getter
@Setter
@Builder
public class UserResponse {
    @NotBlank(message = "username not valid")
    private String username;

    @NotBlank(message = "token not valid")
    private String token;


    @NotNull
    private List<Role> roles;
}

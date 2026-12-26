package com.github.Ignacio.my_Library_In_Spring.DTOs.user;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for optional user profile update fields.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "username not valid")
    private String username;

    @Pattern(regexp = ".*\\S.*", message = "password not valid")
    @Size(min = 5, message = "password size not valid")
    private String password;
}
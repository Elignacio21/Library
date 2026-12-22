package com.github.Ignacio.my_Library_In_Spring.DTOs.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for user requests.
 */
@Getter
@Setter
@Builder
public class UserRequest {

    @NotBlank(message = "username not valid")
    private String username;

    @NotBlank(message = "email not valid")
    @Email(message = "email structure not valid")
    private String email;

    @NotBlank(message="password not valid ")
    @Size(min = 5,message = "password size not valid")
    private String password;
}

package com.github.Ignacio.my_Library_In_Spring.DTOs.user;

import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for public user responses.
 */
@Getter
@Setter
@Builder
public class UserPublicResponse {
    private Long id;
    private String username;
    private List<Role> roles;
    private boolean isPenalized;
    private LocalDateTime penalityDate;
}

package com.github.Ignacio.my_Library_In_Spring.DTOs;

import java.time.LocalDateTime;
import java.util.List;

public class UserPublicResponse {
    private Long id;
    private String username;
    private List<String> roles;
    private boolean isPenalized;
    private LocalDateTime penalityDate;

    public UserPublicResponse(Long id, String username, List<String> roles,boolean isPenalized,LocalDateTime penalityDate) {
        this.id = id;
        this.username = username;
        this.roles = roles;
        this.isPenalized = isPenalized;
        this.penalityDate = penalityDate;
    }

    public boolean isPenalized() {
        return isPenalized;
    }

    public void setPenalized(boolean penalized) {
        isPenalized = penalized;
    }

    public LocalDateTime getPenalityDate() {
        return penalityDate;
    }

    public void setPenalityDate(LocalDateTime penalityDate) {
        this.penalityDate = penalityDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}

package com.backend.hackforge.dto.response;

import com.backend.hackforge.enums.UserRole;

public class AuthResponse {

    private Long userId;
    private String name;
    private String email;
    private UserRole userRole;
    private String token;

    public AuthResponse(Long userId, String name, String email, UserRole userRole, String token) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.userRole = userRole;
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }
}

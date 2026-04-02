package com.tardus.schedulerbackend.auth.dto;

public class AuthResponse {
    
    private String token;
    private String refreshToken;
    private String type = "Bearer";
    private String email;
    private String fullName;
    private Boolean emailVerified;

    // Default constructor
    public AuthResponse() {}

    // Constructor
    public AuthResponse(String token, String refreshToken, String email, String fullName, Boolean emailVerified) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.email = email;
        this.fullName = fullName;
        this.emailVerified = emailVerified;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Boolean getEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified = emailVerified;
    }
}

package com.komou.app;

public class VerifyTotpRequest {
    private Long userId;
    private String token;

    // Getters et Setters


    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
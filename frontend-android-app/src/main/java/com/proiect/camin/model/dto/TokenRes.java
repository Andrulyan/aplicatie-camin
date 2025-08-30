package com.proiect.camin.model.dto;

public class TokenRes {
    private String accessToken;
    private String refreshToken;
    private boolean mustChangePassword;
    
    // Default constructor for Gson
    public TokenRes() {}
    
    // Constructor for backward compatibility
    public TokenRes(String accessToken) {
        this.accessToken = accessToken;
        this.refreshToken = null;
        this.mustChangePassword = false;
    }
    
    // Full constructor
    public TokenRes(String accessToken, String refreshToken, boolean mustChangePassword) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.mustChangePassword = mustChangePassword;
    }
    
    public String getAccessToken() {
        return accessToken;
    }
    
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
    
    public String getRefreshToken() {
        return refreshToken;
    }
    
    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
    
    public boolean isMustChangePassword() {
        return mustChangePassword;
    }
    
    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }
}

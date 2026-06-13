package com.moviemate.backend.dto.response;

public class LoginResponse {

    private String message;
    private String accessToken;
    private String tokenType;
    private UserResponse user;

    public LoginResponse() {
    }

    public LoginResponse(String message, String accessToken, String tokenType, UserResponse user) {
        this.message = message;
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.user = user;
    }

    public String getMessage() {
        return message;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }
}
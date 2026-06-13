package com.moviemate.backend.dto.response;

public class UserResponse {

    private Integer userId;
    private String fullname;
    private String email;
    private String phone;
    private String role;

    public UserResponse() {
    }
    // Không trả password về frontend. Tuyệt đối không đưa passwordHash vào response.
    public UserResponse(Integer userId, String fullname, String email, String phone, String role) {
        this.userId = userId;
        this.fullname = fullname;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
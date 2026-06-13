package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public class DeleteMyAccountRequest {

    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;

    public String getPassword() {
        return password;
    }
}
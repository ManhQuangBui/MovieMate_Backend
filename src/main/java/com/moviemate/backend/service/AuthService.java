package com.moviemate.backend.service;

import com.moviemate.backend.dto.request.*;
import com.moviemate.backend.dto.response.LoginResponse;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.UserResponse;

public interface AuthService {

    LoginResponse loginForMobile(LoginRequest request);
    LoginResponse loginForAdmin(LoginRequest request);
    UserResponse registerForMobile(RegisterRequest request);
    MessageResponse forgotPassword(ForgotPasswordRequest request);

    MessageResponse resetPassword(ResetPasswordRequest request);

    void softDeleteUser(Integer id);

    void softDeleteMyAccount(String username, DeleteMyAccountRequest request);

}
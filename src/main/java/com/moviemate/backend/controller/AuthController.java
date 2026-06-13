package com.moviemate.backend.controller;

import com.moviemate.backend.dto.request.*;
import com.moviemate.backend.dto.response.LoginResponse;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.UserResponse;
import com.moviemate.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobile/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.loginForMobile(request);
    }
    @PostMapping("/register")
    public UserResponse mobileRegister(@Valid @RequestBody RegisterRequest request) {
        return authService.registerForMobile(request);
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
    @DeleteMapping("/me")
    public MessageResponse deleteMyAccount(
            Authentication authentication,
            @Valid @RequestBody DeleteMyAccountRequest request
    ) {
        authService.softDeleteMyAccount(authentication.getName(), request);
        return new MessageResponse("Xóa tài khoản thành công");
    }
}

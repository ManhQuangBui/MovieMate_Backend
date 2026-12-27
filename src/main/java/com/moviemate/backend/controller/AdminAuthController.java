package com.moviemate.backend.controller;

import com.moviemate.backend.dto.request.ForgotPasswordRequest;
import com.moviemate.backend.dto.request.LoginRequest;
import com.moviemate.backend.dto.request.RegisterRequest;
import com.moviemate.backend.dto.request.ResetPasswordRequest;
import com.moviemate.backend.dto.response.LoginResponse;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.UserResponse;
import com.moviemate.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/admin/auth")
@RestController
public class AdminAuthController {
    private final AuthService authService;

    public AdminAuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/login")
    public LoginResponse loginAdmin(@Valid @RequestBody LoginRequest request) {
        return authService.loginForAdmin(request);
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPasswordAdmin(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPasswordAdmin(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
    @GetMapping("/me")
    public UserResponse getCurrentAdmin(Authentication authentication) {
        return authService.getCurrentAdmin(authentication.getName());
    }
}

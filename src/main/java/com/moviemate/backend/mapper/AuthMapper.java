package com.moviemate.backend.mapper;

import com.moviemate.backend.dto.request.RegisterRequest;
import com.moviemate.backend.dto.response.LoginResponse;
import com.moviemate.backend.dto.response.UserResponse;
import com.moviemate.backend.entity.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Locale;

@Component
public class AuthMapper {

    public User toUserEntity(RegisterRequest request, String encodedPassword) {
        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setFullname(request.getFullname().trim());
        user.setDob(request.getDob());
        user.setPhone(request.getPhone().trim());
        user.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));
        user.setPasswordHash(encodedPassword);
        user.setRole("user");
        user.setStatus("active");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return user;
    }

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getFullname(),
                user.getEmail(),
                user.getPhone(),
                user.getRole()
        );
    }

    public LoginResponse toLoginResponse(User user, String accessToken) {
        return new LoginResponse(
                "Login successful",
                accessToken,
                "Bearer",
                toUserResponse(user)
        );
    }
}

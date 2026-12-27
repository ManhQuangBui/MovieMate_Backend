package com.moviemate.backend.mapper;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.dto.request.RegisterRequest;
import com.moviemate.backend.dto.response.LoginResponse;
import com.moviemate.backend.dto.response.UserResponse;
import com.moviemate.backend.dto.response.UserRoleResponse;
import com.moviemate.backend.entity.User;
import com.moviemate.backend.entity.UserRole;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Component
public class AuthMapper {

    private final MessageHelper messageHelper;

    public AuthMapper(MessageHelper messageHelper) {
        this.messageHelper = messageHelper;
    }

    public User toUserEntity(RegisterRequest request, String encodedPassword) {
        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setFullname(request.getFullname().trim());
        user.setDob(request.getDob());
        user.setPhone(request.getPhone().trim());
        user.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));
        user.setPasswordHash(encodedPassword);
        user.setStatus("active");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return user;
    }

    public UserRoleResponse toUserRoleResponse(UserRole ur) {
        return new UserRoleResponse(
                ur.getUserRoleId(),
                ur.getRole().getRoleId(),
                ur.getRole().getCode(),
                ur.getRole().getName(),
                ur.getRole().getScope(),
                ur.getCinema() != null ? ur.getCinema().getCinemaId() : null,
                ur.getCinema() != null ? ur.getCinema().getName() : null
        );
    }

    public UserResponse toUserResponse(
            User user,
            List<UserRole> userRoles,
            List<String> permissions
    ) {
        List<UserRoleResponse> roleResponses = userRoles.stream()
                .map(this::toUserRoleResponse)
                .toList();
        return new UserResponse(
                user.getUserId(),
                user.getFullname(),
                user.getEmail(),
                user.getPhone(),
                roleResponses,
                permissions
        );
    }
    public LoginResponse toLoginResponse(
            User user,
            String accessToken,
            List<UserRole> userRoles,
            List<String> permissions
    ) {
        return new LoginResponse(
                messageHelper.get("success.auth.login"),
                accessToken,
                "Bearer",
                toUserResponse(user, userRoles, permissions)
        );
    }
}

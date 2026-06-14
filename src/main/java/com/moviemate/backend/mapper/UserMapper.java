package com.moviemate.backend.mapper;

import com.moviemate.backend.dto.response.UserProfileResponse;
import com.moviemate.backend.entity.User;
import org.springframework.stereotype.Component;
import com.moviemate.backend.dto.request.UpdateUserProfileRequest;
import java.time.LocalDateTime;

@Component
public class UserMapper {
    public UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getUserId(),
                user.getFullname(),
                user.getEmail(),
                user.getPhone(),
                user.getDob(),
                user.getAvatarUrl()
        );
    }
    public void updateProfile(
            User user,
            UpdateUserProfileRequest request
    ) {
        user.setFullname(request.getFullname().trim());
        user.setPhone(request.getPhone().trim());
        user.setDob(request.getDob());

        // Chuỗi rỗng được đổi thành null để dữ liệu trong database sạch hơn.
        if (request.getAvatarUrl() == null
                || request.getAvatarUrl().isBlank()) {
            user.setAvatarUrl(null);
        } else {
            user.setAvatarUrl(request.getAvatarUrl().trim());
        }

        user.setUpdatedAt(LocalDateTime.now());
    }
}

package com.moviemate.backend.controller;

import com.moviemate.backend.dto.request.DeleteMyAccountRequest;
import com.moviemate.backend.dto.request.UpdateUserProfileRequest;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.UserProfileResponse;
import com.moviemate.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobile/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserProfileResponse getMyProfile(Authentication authentication) {
        // Email này được lấy từ JWT đã xác thực, không nhận userId từ client.
        return userService.getMyProfile(authentication.getName());
    }
    @PutMapping("/me")
    public UserProfileResponse updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateUserProfileRequest request
    ) {
        return userService.updateMyProfile(
                authentication.getName(),
                request
        );
    }
    @DeleteMapping("/me")
    public MessageResponse deleteMyAccount(
            Authentication authentication,
            @Valid @RequestBody DeleteMyAccountRequest request
    ) {
        userService.softDeleteMyAccount(
                authentication.getName(),
                request
        );

        return new MessageResponse("Xóa tài khoản thành công");
    }
}

package com.moviemate.backend.controller;

import com.moviemate.backend.config.ApiPaths;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.request.DeleteMyAccountRequest;
import com.moviemate.backend.dto.request.UpdateUserProfileRequest;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.UserAdminListResponse;
import com.moviemate.backend.dto.response.UserProfileResponse;
import com.moviemate.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping(ApiPaths.MOBILE_USERS)
public class UserController {

    private final UserService userService;
    private final MessageHelper messageHelper;

    public UserController(UserService userService, MessageHelper messageHelper) {
        this.userService = userService;
        this.messageHelper = messageHelper;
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

        return new MessageResponse(messageHelper.get("success.user.delete_my_account"));
    }

}

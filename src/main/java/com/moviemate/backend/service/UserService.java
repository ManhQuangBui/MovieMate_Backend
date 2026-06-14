package com.moviemate.backend.service;

import com.moviemate.backend.dto.request.DeleteMyAccountRequest;
import com.moviemate.backend.dto.response.UserProfileResponse;
import com.moviemate.backend.dto.request.UpdateUserProfileRequest;

public interface UserService {

    UserProfileResponse getMyProfile(String email);
    UserProfileResponse updateMyProfile(String email, UpdateUserProfileRequest request);

    void softDeleteUser(Integer id);

    void softDeleteMyAccount(String username, DeleteMyAccountRequest request);
}
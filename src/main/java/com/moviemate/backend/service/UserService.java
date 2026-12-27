package com.moviemate.backend.service;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.request.DeleteMyAccountRequest;
import com.moviemate.backend.dto.response.UserAdminListResponse;
import com.moviemate.backend.dto.response.UserProfileResponse;
import com.moviemate.backend.dto.request.UpdateUserProfileRequest;

import java.time.LocalDate;

public interface UserService {


    UserProfileResponse getMyProfile(String email);
    UserProfileResponse updateMyProfile(String email, UpdateUserProfileRequest request);
    PageResponse<UserAdminListResponse> getAdminUsers(
            Integer page, Integer size, String keyword, String role, String status,
            LocalDate createdFrom, LocalDate createdTo);

    void softDeleteUser(Integer id);

    void softDeleteMyAccount(String username, DeleteMyAccountRequest request);

}
package com.moviemate.backend.controller;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.config.ApiPaths;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.UserAdminListResponse;
import com.moviemate.backend.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping(ApiPaths.ADMIN_USERS)
public class AdminUserController {

    private final UserService userService;
    private final MessageHelper messageHelper;

    public AdminUserController(UserService userService, MessageHelper messageHelper) {
        this.userService = userService;
        this.messageHelper = messageHelper;
    }

    @DeleteMapping("/{id}")
    public MessageResponse deleteUser(@PathVariable Integer id) {
        userService.softDeleteUser(id);
        return new MessageResponse(messageHelper.get("success.user.delete"));
    }
    @GetMapping
    public PageResponse<UserAdminListResponse> getUsers(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo) {
        return userService.getAdminUsers(page, size, keyword, role, status, createdFrom, createdTo);
    }

}

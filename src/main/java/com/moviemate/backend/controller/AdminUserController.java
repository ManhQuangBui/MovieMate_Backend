package com.moviemate.backend.controller;

import com.moviemate.backend.dto.response.MessageResponse;

import com.moviemate.backend.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @DeleteMapping("/{id}")
    public MessageResponse deleteUser(@PathVariable Integer id) {
        userService.softDeleteUser(id);
        return new MessageResponse("Xóa người dùng thành công");
    }
}
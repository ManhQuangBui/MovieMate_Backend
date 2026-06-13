package com.moviemate.backend.controller;

import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AuthService authService;

    public AdminUserController(AuthService authService) {
        this.authService = authService;
    }

    @DeleteMapping("/{id}")
    public MessageResponse deleteUser(@PathVariable Integer id) {
        authService.softDeleteUser(id);
        return new MessageResponse("Xóa người dùng thành công");
    }
}
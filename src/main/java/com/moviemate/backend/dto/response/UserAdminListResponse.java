package com.moviemate.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserAdminListResponse {
    private Integer userId;
    private String fullname;
    private String email;
    private String phone;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<UserRoleResponse> roles;

    // Constructor 7 tham số dùng trong JPQL; danh sách roles được nạp theo batch ở Service để tránh N+1.
    public UserAdminListResponse(
            Integer userId,
            String fullname,
            String email,
            String phone,
            String status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.userId = userId;
        this.fullname = fullname;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.roles = List.of();
    }
}

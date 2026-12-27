package com.moviemate.backend.dto.response;

import lombok.*;

import java.util.List;

@Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor
public class UserResponse {
    private Integer userId;
    private String fullname;
    private String email;
    private String phone;
    private List<UserRoleResponse> roles;
    private List<String> permissions;
}

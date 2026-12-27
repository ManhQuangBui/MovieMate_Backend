package com.moviemate.backend.dto.response;
import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UserRoleResponse {
    private Integer userRoleId;
    private Integer roleId;
    private String roleCode;
    private String roleName;
    private String scope;
    private Integer cinemaId;
    private String cinemaName;
}
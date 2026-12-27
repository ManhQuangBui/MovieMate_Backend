package com.moviemate.backend.dto.response;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {

    private Integer id;
    private String fullname;
    private String email;
    private String phone;
    private LocalDate dob;
    private String avatarUrl;


}
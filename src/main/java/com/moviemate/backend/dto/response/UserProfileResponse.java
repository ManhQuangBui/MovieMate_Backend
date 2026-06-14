package com.moviemate.backend.dto.response;

import java.time.LocalDate;

public class UserProfileResponse {

    private Integer id;
    private String fullname;
    private String email;
    private String phone;
    private LocalDate dob;
    private String avatarUrl;

    public UserProfileResponse(
            Integer id,
            String fullname,
            String email,
            String phone,
            LocalDate dob,
            String avatarUrl
    ) {
        this.id = id;
        this.fullname = fullname;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.avatarUrl = avatarUrl;
    }

    public Integer getId() {
        return id;
    }

    public String getFullname() {
        return fullname;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getDob() {
        return dob;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
}
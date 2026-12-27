package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class UpdateUserProfileRequest {

    @NotBlank(message = "{validation.user.fullname.not_blank}")
    @Size(max = 100, message = "{validation.user.fullname.max_length}")
    private String fullname;

    @NotBlank(message = "{validation.user.phone.not_blank}")
    @Size(max = 20, message = "{validation.user.phone.max_length}")
    private String phone;

    @Past(message = "{validation.user.dob.past}")
    private LocalDate dob;

    @Size(max = 500, message = "{validation.user.avatar_url.max_length}")
    private String avatarUrl;

}

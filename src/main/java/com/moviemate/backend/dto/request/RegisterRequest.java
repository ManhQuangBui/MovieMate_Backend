package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "{validation.user.fullname.not_blank}")
    private String fullname;

    private LocalDate dob;

    @NotBlank(message = "{validation.user.phone.not_blank}")
    private String phone;

    @NotBlank(message = "{validation.email.not_blank}")
    @Email(message = "{validation.email.invalid}")
    private String email;

    @NotBlank(message = "{validation.password.not_blank}")
    @Size(min = 6, message = "{validation.password.min_length}")
    private String password;

}

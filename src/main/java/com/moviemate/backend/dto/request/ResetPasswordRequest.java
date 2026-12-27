package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "{validation.email.not_blank}")
    @Email(message = "{validation.email.invalid}")
    @Pattern(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "{validation.email.invalid}"
    )
    private String email;

    @NotBlank(message = "{validation.otp.not_blank}")
    private String otpCode;

    @NotBlank(message = "{validation.new_password.not_blank}")
    @Size(min = 6, message = "{validation.password.min_length}")
    private String newPassword;

}

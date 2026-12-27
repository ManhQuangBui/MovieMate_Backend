package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DeleteMyAccountRequest {

    @NotBlank(message = "{validation.password.not_blank}")
    private String password;

}

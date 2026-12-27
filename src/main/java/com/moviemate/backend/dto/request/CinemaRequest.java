package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CinemaRequest {
    @NotBlank(message = "{validation.cinema.name.not_blank}")
    @Size(max = 120, message = "{validation.cinema.name.max_length}")
    private String name;
    @Size(max = 255, message = "{validation.cinema.address.max_length}")
    private String address;
    @NotBlank(message = "{validation.cinema.city.not_blank}")
    @Size(max = 100, message = "{validation.cinema.city.max_length}")
    private String city;
    @Size(max = 20, message = "{validation.cinema.phone.max_length}")
    private String phone;
    @NotBlank(message = "{validation.status.not_blank}")
    private String status;

}

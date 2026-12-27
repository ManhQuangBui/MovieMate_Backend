package com.moviemate.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CinemaDetailResponse {

    private Integer cinemaId;

    private String name;

    private String address;

    private String city;

    private String phone;

    private String status;
}

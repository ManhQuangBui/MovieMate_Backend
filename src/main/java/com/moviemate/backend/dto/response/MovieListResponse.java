package com.moviemate.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovieListResponse {

    private Integer movieId;
    private String title;
    private String posterUrl;
    private Integer duration;
    private BigDecimal rating;
}

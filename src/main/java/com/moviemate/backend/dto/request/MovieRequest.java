package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class MovieRequest {

    @NotBlank(message = "{validation.movie.title.not_blank}")
    @Size(max = 255, message = "{validation.movie.title.max_length}")
    private String title;

    private String description;

    @Size(max = 500, message = "{validation.movie.poster_url.max_length}")
    private String posterUrl;

    @Size(max = 500, message = "{validation.movie.trailer_url.max_length}")
    private String trailerUrl;

    @NotNull(message = "{validation.movie.duration.not_null}")
    @Min(value = 1, message = "{validation.movie.duration.min}")
    private Integer duration;

    private LocalDate releaseDate;

    @DecimalMin(value = "0.0", message = "{validation.movie.rating.min}")
    @DecimalMax(value = "10.0", message = "{validation.movie.rating.max}")
    private BigDecimal rating;

    @NotBlank(message = "{validation.movie.status.not_blank}")
    private String status;

}

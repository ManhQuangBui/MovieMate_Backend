package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ShowtimeRequest {

    @NotNull(message = "{validation.showtime.movie_id.not_null}")
    private Integer movieId;

    @NotNull(message = "{validation.showtime.room_id.not_null}")
    private Integer roomId;

    @NotNull(message = "{validation.showtime.format_id.not_null}")
    private Integer formatId;

    @NotNull(message = "{validation.showtime.start_at.not_null}")
    private LocalDateTime startAt;

    @NotNull(message = "{validation.showtime.cleanup_minutes.not_null}")
    @Min(value = 0, message = "{validation.showtime.cleanup_minutes.min}")
    private Integer cleanupMinutes;

    @NotNull(message = "{validation.showtime.base_price.not_null}")
    @DecimalMin(value = "0.0", message = "{validation.showtime.base_price.min}")
    private BigDecimal basePrice;

    private String status;
}

package com.moviemate.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShowtimeDetailResponse {

    private Integer showtimeId;

    private Integer movieId;
    private String movieTitle;
    private Integer movieDuration;

    private Integer cinemaId;
    private String cinemaName;

    private Integer roomId;
    private String roomName;

    private Integer formatId;
    private String formatName;
    private BigDecimal formatExtraPrice;

    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer cleanupMinutes;
    private BigDecimal basePrice;
    private String status;
}
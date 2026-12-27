package com.moviemate.backend.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SeatAdminResponse {
    private Integer seatId;
    private Integer roomId;
    private String roomName;
    private Integer cinemaId;
    private String cinemaName;
    private String seatNumber;
    private String seatRow;
    private Integer seatCol;
    private Integer seatTypeId;
    private String seatTypeName;
    private BigDecimal extraPrice;
    private String status;
    private Integer width;
}

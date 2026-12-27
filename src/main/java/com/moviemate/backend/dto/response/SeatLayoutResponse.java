package com.moviemate.backend.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SeatLayoutResponse {
    private Integer seatId;
    private String seatNumber;
    private String seatRow;
    private Integer seatCol;
    private String seatTypeName;
    private BigDecimal extraPrice;
    private String status;
    private Integer width;


}

package com.moviemate.backend.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RoomDetailResponse {

    private Integer roomId;
    private Integer cinemaId;
    private String cinemaName;
    private Integer roomTypeId;
    private String roomTypeName;
    private BigDecimal roomTypeExtraPrice;
    private String name;
    private Integer seatingCapacity;
    private String status;


}
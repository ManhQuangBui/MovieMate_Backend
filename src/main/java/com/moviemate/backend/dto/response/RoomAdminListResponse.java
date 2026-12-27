package com.moviemate.backend.dto.response;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RoomAdminListResponse {

    private Integer roomId;
    private Integer cinemaId;
    private String cinemaName;
    private Integer roomTypeId;
    private String roomTypeName;
    private String name;
    private Integer seatingCapacity;
    private String status;


}
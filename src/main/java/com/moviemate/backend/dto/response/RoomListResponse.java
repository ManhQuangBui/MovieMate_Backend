package com.moviemate.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoomListResponse {

    private Integer roomId;
    private String name;
    private String roomTypeName;
    private Integer seatingCapacity;

}

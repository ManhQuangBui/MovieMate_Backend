package com.moviemate.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RoomRequest {

    @NotNull(message = "{validation.room.cinema_id.not_null}")
    private Integer cinemaId;

    @NotNull(message = "{validation.room.room_type_id.not_null}")
    private Integer roomTypeId;

    @NotBlank(message = "{validation.room.name.not_blank}")
    @Size(max = 50, message = "{validation.room.name.max_length}")
    private String name;

    @NotNull(message = "{validation.room.seating_capacity.not_null}")
    @Min(value = 1, message = "{validation.room.seating_capacity.min}")
    private Integer seatingCapacity;

    @NotBlank(message = "{validation.status.not_blank}")
    private String status;

}

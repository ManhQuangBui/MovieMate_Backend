package com.moviemate.backend.mapper;

import com.moviemate.backend.dto.request.RoomRequest;
import com.moviemate.backend.dto.response.RoomDetailResponse;
import com.moviemate.backend.entity.Cinema;
import com.moviemate.backend.entity.Room;
import com.moviemate.backend.entity.RoomType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class RoomMapper {

    public Room toEntity(
            RoomRequest request,
            Cinema cinema,
            RoomType roomType
    ) {
        LocalDateTime now = LocalDateTime.now();

        Room room = new Room();
        room.setCinema(cinema);
        room.setRoomType(roomType);
        room.setName(request.getName().trim());
        room.setSeatingCapacity(request.getSeatingCapacity());
        room.setStatus(request.getStatus().trim().toLowerCase());
        room.setCreatedAt(now);
        room.setUpdatedAt(now);

        return room;
    }

    public void updateEntity(
            Room room,
            RoomRequest request,
            Cinema cinema,
            RoomType roomType
    ) {
        room.setCinema(cinema);
        room.setRoomType(roomType);
        room.setName(request.getName().trim());
        room.setSeatingCapacity(request.getSeatingCapacity());
        room.setStatus(request.getStatus().trim().toLowerCase());
        room.setUpdatedAt(LocalDateTime.now());
    }

    public RoomDetailResponse toDetailResponse(Room room) {
        return new RoomDetailResponse(
                room.getRoomId(),
                room.getCinema().getCinemaId(),
                room.getCinema().getName(),
                room.getRoomType().getRoomTypeId(),
                room.getRoomType().getName(),
                room.getRoomType().getExtraPrice(),
                room.getName(),
                room.getSeatingCapacity(),
                room.getStatus()
        );
    }
}
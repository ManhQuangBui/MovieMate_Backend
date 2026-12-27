package com.moviemate.backend.service.impl;

import com.moviemate.backend.dto.response.SeatAdminResponse;
import com.moviemate.backend.dto.response.SeatLayoutResponse;
import com.moviemate.backend.entity.Room;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.repository.RoomRepository;
import com.moviemate.backend.repository.SeatRepository;
import com.moviemate.backend.service.SeatService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SeatServiceImpl implements SeatService {

    private final SeatRepository seatRepository;
    private final RoomRepository roomRepository;

    public SeatServiceImpl(
            SeatRepository seatRepository,
            RoomRepository roomRepository
    ) {
        this.seatRepository = seatRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    public List<SeatLayoutResponse> getSeatLayout(Integer roomId) {
        Room room = findUndeletedRoomById(roomId);

        if (!"active".equalsIgnoreCase(room.getStatus())) {
            throw new AppException(
                    "ROOM_NOT_ACTIVE",
                    HttpStatus.NOT_FOUND
            );
        }

        return seatRepository.findLayoutByRoomId(room.getRoomId());
    }

    @Override
    public List<SeatAdminResponse> getAdminSeats(Integer roomId) {
        Room room = findUndeletedRoomById(roomId);

        return seatRepository.findAdminSeatsByRoomId(room.getRoomId());
    }

    private Room findUndeletedRoomById(Integer roomId) {
        return roomRepository
                .findByRoomIdAndDeletedAtIsNull(roomId)
                .orElseThrow(() -> new AppException(
                        "ROOM_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));
    }
}

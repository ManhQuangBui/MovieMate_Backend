package com.moviemate.backend.validator;

import com.moviemate.backend.dto.request.RoomRequest;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.repository.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class RoomValidator {

    private static final Set<String> VALID_STATUSES =
            Set.of("active", "maintenance", "inactive");

    private final RoomRepository roomRepository;

    public RoomValidator(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public void validateCreate(RoomRequest request) {
        validateStatus(request.getStatus());

        String roomName = request.getName().trim();

        boolean roomExists =
                roomRepository
                        .existsByCinema_CinemaIdAndNameIgnoreCaseAndDeletedAtIsNull(
                                request.getCinemaId(),
                                roomName
                        );

        if (roomExists) {
            throw new AppException(
                    "ROOM_ALREADY_EXISTS",
                    HttpStatus.CONFLICT
            );
        }
    }

    public void validateUpdate(
            Integer roomId,
            RoomRequest request
    ) {
        validateStatus(request.getStatus());

        String roomName = request.getName().trim();

        boolean roomExists =
                roomRepository
                        .existsByCinema_CinemaIdAndNameIgnoreCaseAndRoomIdNotAndDeletedAtIsNull(
                                request.getCinemaId(),
                                roomName,
                                roomId
                        );

        if (roomExists) {
            throw new AppException(
                    "ROOM_ALREADY_EXISTS",
                    HttpStatus.CONFLICT
            );
        }
    }

    public void validateStatus(String status) {
        String normalizedStatus =
                status == null ? null : status.trim().toLowerCase();

        if (normalizedStatus == null
                || !VALID_STATUSES.contains(normalizedStatus)) {
            throw new AppException(
                    "ROOM_INVALID_STATUS",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}

package com.moviemate.backend.service.impl;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.common.utils.PageableUtils;
import com.moviemate.backend.common.utils.SoftDeleteUtils;
import com.moviemate.backend.dto.request.RoomRequest;
import com.moviemate.backend.dto.response.RoomAdminListResponse;
import com.moviemate.backend.dto.response.RoomDetailResponse;
import com.moviemate.backend.dto.response.RoomListResponse;
import com.moviemate.backend.entity.Cinema;
import com.moviemate.backend.entity.Room;
import com.moviemate.backend.entity.RoomType;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.mapper.RoomMapper;
import com.moviemate.backend.repository.CinemaRepository;
import com.moviemate.backend.repository.RoomRepository;
import com.moviemate.backend.repository.RoomTypeRepository;
import com.moviemate.backend.service.RoomService;
import com.moviemate.backend.validator.CinemaValidator;
import com.moviemate.backend.validator.RoomValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final CinemaRepository cinemaRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomMapper roomMapper;
    private final RoomValidator roomValidator;
    private final CinemaValidator cinemaValidator;

    public RoomServiceImpl(RoomRepository roomRepository, CinemaRepository cinemaRepository, RoomTypeRepository roomTypeRepository, RoomMapper roomMapper, RoomValidator roomValidator, CinemaValidator cinemaValidator) {
        this.roomRepository = roomRepository;
        this.cinemaRepository = cinemaRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomMapper = roomMapper;
        this.roomValidator = roomValidator;
        this.cinemaValidator = cinemaValidator;
    }

    @Override
    public PageResponse<RoomListResponse> getActiveRoomsByCinemaId(Integer cinemaId, Integer page, Integer size) {
        Cinema cinema = findActiveCinemaById(cinemaId);

        Pageable pageable = PageableUtils.createPageable(
                page,
                size,
                "roomId",
                "asc"
        );

        Page<RoomListResponse> result =
                roomRepository.findActiveRoomsByCinemaId(
                        cinema.getCinemaId(),
                        pageable
                );

        return PageResponse.from(result);
    }

    @Override
    public PageResponse<RoomAdminListResponse> getAdminRooms(Integer page, Integer size, Integer cinemaId, String status) {
        Pageable pageable = PageableUtils.createPageable(
                page,
                size,
                "roomId",
                "desc"
        );

        String safeStatus =
                status == null || status.isBlank()
                        ? ""
                        : status.trim().toLowerCase();

        if (!safeStatus.isEmpty()) {
            roomValidator.validateStatus(safeStatus);
        }

        int safeCinemaId = cinemaId == null ? 0 : cinemaId;

        Page<RoomAdminListResponse> result =
                roomRepository.findAdminRooms(
                        safeCinemaId,
                        safeStatus,
                        pageable
                );

        return PageResponse.from(result);
    }

    @Override
    @Transactional
    public RoomDetailResponse createRoom(RoomRequest request) {
        Cinema cinema = findActiveCinemaById(request.getCinemaId());
        RoomType roomType = findActiveRoomTypeById(request.getRoomTypeId());

        roomValidator.validateCreate(request);

        Room room = roomMapper.toEntity(request, cinema, roomType);
        Room savedRoom = roomRepository.save(room);

        return roomMapper.toDetailResponse(savedRoom);
    }

    @Override
    @Transactional
    public RoomDetailResponse updateRoom(Integer roomId, RoomRequest request) {
        Room room = findUndeletedRoomById(roomId);
        Cinema cinema = findActiveCinemaById(request.getCinemaId());
        RoomType roomType = findActiveRoomTypeById(request.getRoomTypeId());

        roomValidator.validateUpdate(roomId, request);

        roomMapper.updateEntity(room, request, cinema, roomType);
        Room updatedRoom = roomRepository.save(room);

        return roomMapper.toDetailResponse(updatedRoom);
    }

    @Override
    @Transactional
    public void deleteRoom(Integer roomId) {
        LocalDateTime now = LocalDateTime.now();

        Room room = findUndeletedRoomById(roomId);
        // Đổi tên khi xóa mềm để giải phóng unique constraint (cinema_id, name) cho phép tạo lại tên cũ.
        room.setName(SoftDeleteUtils.buildDeletedName(room.getRoomId(), room.getName(), 50));
        room.setDeletedAt(now);
        room.setUpdatedAt(now);
        room.setStatus("inactive");

        roomRepository.save(room);
    }
    private Room findUndeletedRoomById(Integer roomId) {
        return roomRepository
                .findByRoomIdAndDeletedAtIsNull(roomId)
                .orElseThrow(() -> new AppException(
                        "ROOM_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));
    }

    private Cinema findActiveCinemaById(Integer cinemaId) {
        return cinemaRepository
                .findByCinemaIdAndStatusAndDeletedAtIsNull(
                        cinemaId,
                        "active"
                )
                .orElseThrow(() -> new AppException(
                        "CINEMA_NOT_FOUND",
                        "error.CINEMA_ACTIVE_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));
    }

    private Cinema findUndeletedCinemaById(Integer cinemaId) {
        return cinemaRepository
                .findByCinemaIdAndDeletedAtIsNull(cinemaId)
                .orElseThrow(() -> new AppException(
                        "CINEMA_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));
    }

    private RoomType findActiveRoomTypeById(Integer roomTypeId) {
        return roomTypeRepository
                .findByRoomTypeIdAndStatus(
                        roomTypeId,
                        "active"
                )
                .orElseThrow(() -> new AppException(
                        "ROOM_TYPE_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));
    }
}

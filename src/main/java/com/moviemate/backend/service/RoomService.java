package com.moviemate.backend.service;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.request.RoomRequest;
import com.moviemate.backend.dto.response.RoomAdminListResponse;
import com.moviemate.backend.dto.response.RoomDetailResponse;
import com.moviemate.backend.dto.response.RoomListResponse;

public interface RoomService {

    PageResponse<RoomListResponse> getActiveRoomsByCinemaId(
            Integer cinemaId,
            Integer page,
            Integer size
    );

    PageResponse<RoomAdminListResponse> getAdminRooms(
            Integer page,
            Integer size,
            Integer cinemaId,
            String status
    );

    RoomDetailResponse createRoom(RoomRequest request);

    RoomDetailResponse updateRoom(
            Integer roomId,
            RoomRequest request
    );

    void deleteRoom(Integer roomId);
}
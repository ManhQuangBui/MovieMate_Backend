package com.moviemate.backend.controller;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.config.ApiPaths;
import com.moviemate.backend.dto.request.RoomRequest;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.RoomAdminListResponse;
import com.moviemate.backend.dto.response.RoomDetailResponse;
import com.moviemate.backend.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN_ROOMS)
public class AdminRoomController {

    private final RoomService roomService;
    private final MessageHelper messageHelper;

    public AdminRoomController(RoomService roomService, MessageHelper messageHelper) {
        this.roomService = roomService;
        this.messageHelper = messageHelper;
    }

    @GetMapping
    public PageResponse<RoomAdminListResponse> getAdminRooms(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer cinemaId,
            @RequestParam(required = false) String status
    ) {
        return roomService.getAdminRooms(
                page,
                size,
                cinemaId,
                status
        );
    }

    @PostMapping
    public RoomDetailResponse createRoom(
            @Valid @RequestBody RoomRequest request
    ) {
        return roomService.createRoom(request);
    }

    @PutMapping("/{roomId}")
    public RoomDetailResponse updateRoom(
            @PathVariable Integer roomId,
            @Valid @RequestBody RoomRequest request
    ) {
        return roomService.updateRoom(roomId, request);
    }

    @DeleteMapping("/{roomId}")
    public MessageResponse deleteRoom(
            @PathVariable Integer roomId
    ) {
        roomService.deleteRoom(roomId);

        return new MessageResponse(messageHelper.get("success.room.delete"));
    }
}

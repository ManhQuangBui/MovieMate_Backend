package com.moviemate.backend.controller;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.response.RoomListResponse;
import com.moviemate.backend.service.RoomService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobile/cinemas/{cinemaId}/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public PageResponse<RoomListResponse> getActiveRoomsByCinema(
            @PathVariable Integer cinemaId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return roomService.getActiveRoomsByCinemaId(
                cinemaId,
                page,
                size
        );
    }
}
package com.moviemate.backend.controller;

import com.moviemate.backend.config.ApiPaths;

import com.moviemate.backend.dto.response.SeatAdminResponse;
import com.moviemate.backend.service.SeatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.ADMIN_ROOM_SEATS)
public class AdminSeatController {
    private final SeatService seatService;

    public AdminSeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping
    public List<SeatAdminResponse> getSeats(@PathVariable("roomId") Integer roomId) {
        return seatService.getAdminSeats(roomId);
    }
}

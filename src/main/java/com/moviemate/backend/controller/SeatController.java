package com.moviemate.backend.controller;

import com.moviemate.backend.dto.response.SeatLayoutResponse;
import com.moviemate.backend.service.SeatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/mobile/rooms/{roomId}/seats")
public class SeatController {
    private final SeatService seatService;
    
    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping
    public List<SeatLayoutResponse> getSeats(@PathVariable("roomId") Integer roomId) {
        return seatService.getSeatLayout(roomId);
    }
}

package com.moviemate.backend.service;

import com.moviemate.backend.dto.response.SeatAdminResponse;
import com.moviemate.backend.dto.response.SeatLayoutResponse;

import java.util.List;

public interface SeatService {

    List<SeatLayoutResponse> getSeatLayout(Integer roomId);

    List<SeatAdminResponse> getAdminSeats(Integer roomId);
}
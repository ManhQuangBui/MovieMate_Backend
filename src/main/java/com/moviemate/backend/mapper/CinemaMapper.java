package com.moviemate.backend.mapper;

import com.moviemate.backend.dto.request.CinemaRequest;
import com.moviemate.backend.dto.response.CinemaDetailResponse;
import com.moviemate.backend.entity.Cinema;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CinemaMapper {
    public Cinema toEntity(CinemaRequest request) {
        LocalDateTime now = LocalDateTime.now();

        Cinema cinema = new Cinema();
        cinema.setName(request.getName().trim());
        cinema.setAddress(normalizeNullable(request.getAddress()));
        cinema.setCity(request.getCity().trim());
        cinema.setPhone(normalizeNullable(request.getPhone()));
        cinema.setStatus(request.getStatus().trim());
        cinema.setCreatedAt(now);
        cinema.setUpdatedAt(now);
        return cinema;
    }
    public void updateEntity(Cinema cinema, CinemaRequest request) {
        cinema.setName(request.getName().trim());
        cinema.setAddress(normalizeNullable(request.getAddress()));
        cinema.setCity(request.getCity().trim());
        cinema.setPhone(normalizeNullable(request.getPhone()));
        cinema.setStatus(request.getStatus().trim());
        cinema.setUpdatedAt(LocalDateTime.now());
    }
    public CinemaDetailResponse toResponse(Cinema cinema) {
        return new CinemaDetailResponse(
                cinema.getCinemaId(),
                cinema.getName(),
                cinema.getAddress(),
                cinema.getCity(),
                cinema.getPhone(),
                cinema.getStatus()
        );
    }
    private String normalizeNullable(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}

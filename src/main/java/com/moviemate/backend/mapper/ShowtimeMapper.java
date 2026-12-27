package com.moviemate.backend.mapper;

import com.moviemate.backend.dto.request.ShowtimeRequest;
import com.moviemate.backend.dto.response.ShowtimeDetailResponse;
import com.moviemate.backend.entity.Format;
import com.moviemate.backend.entity.Movie;
import com.moviemate.backend.entity.Room;
import com.moviemate.backend.entity.Showtime;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ShowtimeMapper {

    public Showtime toEntity(
            ShowtimeRequest request,
            Movie movie,
            Room room,
            Format format,
            LocalDateTime endAt,
            String status
    ) {
        LocalDateTime now = LocalDateTime.now();

        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setRoom(room);
        showtime.setFormat(format);
        showtime.setStartAt(request.getStartAt());
        showtime.setEndAt(endAt);
        showtime.setCleanupMinutes(request.getCleanupMinutes());
        showtime.setBasePrice(request.getBasePrice());
        showtime.setStatus(status);
        showtime.setCreatedAt(now);
        showtime.setUpdatedAt(now);

        return showtime;
    }

    public void updateEntity(
            Showtime showtime,
            ShowtimeRequest request,
            Movie movie,
            Room room,
            Format format,
            LocalDateTime endAt,
            String status
    ) {
        showtime.setMovie(movie);
        showtime.setRoom(room);
        showtime.setFormat(format);
        showtime.setStartAt(request.getStartAt());
        showtime.setEndAt(endAt);
        showtime.setCleanupMinutes(request.getCleanupMinutes());
        showtime.setBasePrice(request.getBasePrice());
        showtime.setStatus(status);
        showtime.setUpdatedAt(LocalDateTime.now());
    }

    public ShowtimeDetailResponse toDetailResponse(Showtime showtime) {
        return new ShowtimeDetailResponse(
                showtime.getShowtimeId(),
                showtime.getMovie().getMovieId(),
                showtime.getMovie().getTitle(),
                showtime.getMovie().getDuration(),
                showtime.getRoom().getCinema().getCinemaId(),
                showtime.getRoom().getCinema().getName(),
                showtime.getRoom().getRoomId(),
                showtime.getRoom().getName(),
                showtime.getFormat().getFormatId(),
                showtime.getFormat().getName(),
                showtime.getFormat().getExtraPrice(),
                showtime.getStartAt(),
                showtime.getEndAt(),
                showtime.getCleanupMinutes(),
                showtime.getBasePrice(),
                showtime.getStatus()
        );
    }
}
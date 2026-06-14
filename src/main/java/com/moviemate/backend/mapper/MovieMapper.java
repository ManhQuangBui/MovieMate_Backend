package com.moviemate.backend.mapper;

import com.moviemate.backend.dto.request.MovieRequest;
import com.moviemate.backend.dto.response.MovieDetailResponse;
import com.moviemate.backend.entity.Movie;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MovieMapper {

    public Movie toEntity(MovieRequest request) {
        Movie movie = new Movie();

        movie.setTitle(request.getTitle().trim());
        movie.setDescription(request.getDescription());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setTrailerUrl(request.getTrailerUrl());
        movie.setDuration(request.getDuration());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setRating(request.getRating());
        movie.setStatus(request.getStatus().trim());
        movie.setCreatedAt(LocalDateTime.now());
        movie.setUpdatedAt(LocalDateTime.now());

        return movie;
    }

    public void updateEntity(Movie movie, MovieRequest request) {
        movie.setTitle(request.getTitle().trim());
        movie.setDescription(request.getDescription());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setTrailerUrl(request.getTrailerUrl());
        movie.setDuration(request.getDuration());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setRating(request.getRating());
        movie.setStatus(request.getStatus().trim());
        movie.setUpdatedAt(LocalDateTime.now());
    }
//  Mapping giúp bảo mật thông tin
//  Chỉnh sủa dữ liệu cho hợp lý
//  Chống vòng lặp vô tận
    public MovieDetailResponse toResponse(Movie movie) {
        return new MovieDetailResponse(
                movie.getMovieId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getPosterUrl(),
                movie.getTrailerUrl(),
                movie.getDuration(),
                movie.getReleaseDate(),
                movie.getRating(),
                movie.getStatus()
                // Chủ động BỎ LẠI những phần không cần thiết
                // KHÔNG lấy entity.getDeletedAt() ra đây
        );
    }
}

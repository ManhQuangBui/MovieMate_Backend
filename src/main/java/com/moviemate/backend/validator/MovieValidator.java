package com.moviemate.backend.validator;

import com.moviemate.backend.dto.request.MovieRequest;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.repository.MovieRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class MovieValidator {

    private static final Set<String> VALID_STATUSES = Set.of(
            "now_showing",
            "early_show",
            "coming_soon",
            "ended"
    );

    private final MovieRepository movieRepository;

    public MovieValidator(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public void validateCreate(MovieRequest request) {
        validateStatus(request.getStatus());

        if (movieRepository.existsByTitleIgnoreCaseAndDeletedAtIsNull(request.getTitle().trim())) {
            throw new AppException(
                    "MOVIE_TITLE_EXISTS",
                    "Movie title already exists",
                    HttpStatus.CONFLICT
            );
        }
    }

    public void validateUpdate(Integer movieId, MovieRequest request) {
        validateStatus(request.getStatus());

        movieRepository.findByTitleIgnoreCaseAndDeletedAtIsNull(request.getTitle().trim())
                .filter(movie -> !movie.getMovieId().equals(movieId))
                .ifPresent(movie -> {
                    throw new AppException(
                            "MOVIE_TITLE_EXISTS",
                            "Movie title already exists",
                            HttpStatus.CONFLICT
                    );
                });
    }

    public void validateStatus(String status) {
        if (status == null || !VALID_STATUSES.contains(status.trim())) {
            throw new AppException(
                    "MOVIE_INVALID_STATUS",
                    "Movie status is invalid",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}

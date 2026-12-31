package com.moviemate.backend.controller;

import com.moviemate.backend.config.ApiPaths;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.response.MovieDetailResponse;
import com.moviemate.backend.dto.response.MovieListResponse;
import com.moviemate.backend.service.MovieService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.MOBILE_MOVIES)
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public PageResponse<MovieListResponse> getAllMovies(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return movieService.getAllMovies(page, size);
    }

    @GetMapping("/{movieId}")
    public MovieDetailResponse getMovieById(@PathVariable Integer movieId) {
        return movieService.getMovieById(movieId);
    }

    @GetMapping("/status/{status}")
    public PageResponse<MovieListResponse> getMoviesByStatus(
            @PathVariable String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return movieService.getMoviesByStatus(status, page, size);
    }
}

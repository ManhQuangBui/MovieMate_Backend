package com.moviemate.backend.controller;

import com.moviemate.backend.config.ApiPaths;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.request.MovieRequest;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.MovieAdminListResponse;
import com.moviemate.backend.dto.response.MovieDetailResponse;
import com.moviemate.backend.dto.response.UserAdminListResponse;
import com.moviemate.backend.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping(ApiPaths.ADMIN_MOVIES)
public class AdminMovieController {

    private final MovieService movieService;
    private final MessageHelper messageHelper;

    public AdminMovieController(MovieService movieService, MessageHelper messageHelper) {
        this.movieService = movieService;
        this.messageHelper = messageHelper;
    }

    @GetMapping
    public PageResponse<MovieAdminListResponse> getAdminMovies(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status
    ) {
        return movieService.getAdminMovies(page, size, keyword, status);
    }

    @PostMapping
    public MovieDetailResponse createMovie(@Valid @RequestBody MovieRequest request) {
        return movieService.createMovie(request);
    }

    @PutMapping("/{movieId}")
    public MovieDetailResponse updateMovie(
            @PathVariable Integer movieId,
            @Valid @RequestBody MovieRequest request
    ) {
        return movieService.updateMovie(movieId, request);
    }

    @DeleteMapping("/{movieId}")
    public MessageResponse deleteMovie(@PathVariable Integer movieId) {
        movieService.deleteMovie(movieId);
        return new MessageResponse(messageHelper.get("success.movie.delete"));
    }

}

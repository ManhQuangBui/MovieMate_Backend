package com.moviemate.backend.service;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.request.MovieRequest;
import com.moviemate.backend.dto.response.MovieAdminListResponse;
import com.moviemate.backend.dto.response.MovieResponse;

public interface MovieService {

    PageResponse<MovieResponse> getAllMovies(Integer page, Integer size);

    MovieResponse getMovieById(Integer movieId);

    PageResponse<MovieResponse> getMoviesByStatus(String status, Integer page, Integer size);

    MovieResponse createMovie(MovieRequest request);

    MovieResponse updateMovie(Integer movieId, MovieRequest request);

    void deleteMovie(Integer movieId);

    PageResponse<MovieAdminListResponse> getAdminMovies(
            Integer page,
            Integer size,
            String keyword,
            String status
    );
}

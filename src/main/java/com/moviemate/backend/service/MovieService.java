package com.moviemate.backend.service;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.request.MovieRequest;
import com.moviemate.backend.dto.response.MovieAdminListResponse;
import com.moviemate.backend.dto.response.MovieDetailResponse;
import com.moviemate.backend.dto.response.MovieListResponse;

public interface MovieService {

    PageResponse<MovieListResponse> getAllMovies(Integer page, Integer size);

    MovieDetailResponse getMovieById(Integer movieId);

    PageResponse<MovieListResponse> getMoviesByStatus(String status, Integer page, Integer size);

    MovieDetailResponse createMovie(MovieRequest request);

    MovieDetailResponse updateMovie(Integer movieId, MovieRequest request);

    void deleteMovie(Integer movieId);

    PageResponse<MovieAdminListResponse> getAdminMovies(
            Integer page,
            Integer size,
            String keyword,
            String status
    );
}

package com.moviemate.backend.service.impl;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.common.utils.PageableUtils;
import com.moviemate.backend.dto.request.MovieRequest;
import com.moviemate.backend.dto.response.MovieAdminListResponse;
import com.moviemate.backend.dto.response.MovieDetailResponse;
import com.moviemate.backend.dto.response.MovieListResponse;
import com.moviemate.backend.entity.Movie;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.mapper.MovieMapper;
import com.moviemate.backend.repository.MovieRepository;
import com.moviemate.backend.service.MovieService;
import com.moviemate.backend.validator.MovieValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
// Mặc định các hàm chỉ đọc dữ liệu. Hàm có ghi dữ liệu sẽ tự khai báo @Transactional riêng.
@Transactional(readOnly = true)
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final MovieValidator movieValidator;
    private final MovieMapper movieMapper;

    public MovieServiceImpl(
            MovieRepository movieRepository,
            MovieValidator movieValidator,
            MovieMapper movieMapper
    ) {
        this.movieRepository = movieRepository;
        this.movieValidator = movieValidator;
        this.movieMapper = movieMapper;
    }

    @Override
    public PageResponse<MovieListResponse> getAllMovies(Integer page, Integer size) {
        Pageable pageable = PageableUtils.createPageable(page, size, "movieId", "desc");
        Page<MovieListResponse> result = movieRepository.findActiveMovies(pageable);

        return PageResponse.from(result);
    }

    @Override
    public MovieDetailResponse getMovieById(Integer movieId) {
        return movieMapper.toResponse(findActiveMovieById(movieId));
    }

    @Override
    public PageResponse<MovieListResponse> getMoviesByStatus(
            String status,
            Integer page,
            Integer size
    ) {
        movieValidator.validateStatus(status);
        Pageable pageable = PageableUtils.createPageable(page, size, "movieId", "desc");
        Page<MovieListResponse> result =
                movieRepository.findActiveMoviesByStatus(status.trim(), pageable);

        return PageResponse.from(result);
    }

    @Override
    @Transactional
    public MovieDetailResponse createMovie(MovieRequest request) {
        movieValidator.validateCreate(request);
        Movie savedMovie = movieRepository.save(movieMapper.toEntity(request));
        return movieMapper.toResponse(savedMovie);
    }

    @Override
    @Transactional
    public MovieDetailResponse updateMovie(Integer movieId, MovieRequest request) {
        Movie movie = findActiveMovieById(movieId);
        movieValidator.validateUpdate(movieId, request);
        movieMapper.updateEntity(movie, request);
        return movieMapper.toResponse(movieRepository.save(movie));
    }

    @Override
    @Transactional
    public void deleteMovie(Integer movieId) {
        Movie movie = findActiveMovieById(movieId);
        movie.setDeletedAt(LocalDateTime.now());
        movie.setUpdatedAt(LocalDateTime.now());
        movieRepository.save(movie);
    }

    @Override
    public PageResponse<MovieAdminListResponse> getAdminMovies(
            Integer page,
            Integer size,
            String keyword,
            String status
    ) {
        Pageable pageable = PageableUtils.createPageable(page, size, "movieId", "desc");
        // Không truyền null xuống PostgreSQL: rỗng/null đổi thành "%" (LIKE) hoặc "".
        String keywordPattern = keyword == null || keyword.isBlank()
                ? "%"
                : "%" + keyword.trim().toLowerCase() + "%";
        String safeStatus = status == null || status.isBlank() ? "" : status.trim();

        if (!safeStatus.isEmpty()) {
            movieValidator.validateStatus(safeStatus);
        }

        Page<MovieAdminListResponse> result = movieRepository.searchAdminMovies(
                keywordPattern,
                safeStatus,
                pageable
        );

        return PageResponse.from(result);
    }

    private Movie findActiveMovieById(Integer movieId) {
        return movieRepository.findByMovieIdAndDeletedAtIsNull(movieId)
                .orElseThrow(() -> new AppException(
                        "MOVIE_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));
    }
}

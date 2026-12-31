package com.moviemate.backend.repository;

import com.moviemate.backend.dto.response.MovieAdminListResponse;
import com.moviemate.backend.dto.response.MovieListResponse;
import com.moviemate.backend.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    @Query(
            value = """
                SELECT new com.moviemate.backend.dto.response.MovieListResponse(
                    m.movieId,
                    m.title,
                    m.posterUrl,
                    m.duration,
                    m.rating
                )
                FROM Movie m
                WHERE m.deletedAt IS NULL
                """,
            countQuery = """
                SELECT COUNT(m)
                FROM Movie m
                WHERE m.deletedAt IS NULL
                """
    )
    Page<MovieListResponse> findActiveMovies(Pageable pageable);

    @Query(
            value = """
                SELECT new com.moviemate.backend.dto.response.MovieListResponse(
                    m.movieId,
                    m.title,
                    m.posterUrl,
                    m.duration,
                    m.rating
                )
                FROM Movie m
                WHERE m.status = :status
                  AND m.deletedAt IS NULL
                """,
            countQuery = """
                SELECT COUNT(m)
                FROM Movie m
                WHERE m.status = :status
                  AND m.deletedAt IS NULL
                """
    )
    Page<MovieListResponse> findActiveMoviesByStatus(
            @Param("status") String status,
            Pageable pageable
    );

    Optional<Movie> findByMovieIdAndDeletedAtIsNull(Integer movieId);

    boolean existsByTitleIgnoreCaseAndDeletedAtIsNull(String title);

    Optional<Movie> findByTitleIgnoreCaseAndDeletedAtIsNull(String title);

    @Query(
            value = """
                SELECT new com.moviemate.backend.dto.response.MovieAdminListResponse(
                    m.movieId,
                    m.title,
                    m.posterUrl,
                    m.duration,
                    m.status
                )
                FROM Movie m
                WHERE m.deletedAt IS NULL
                  AND LOWER(m.title) LIKE :keyword
                  AND (:status = '' OR m.status = :status)
                """,
            countQuery = """
                SELECT COUNT(m)
                FROM Movie m
                WHERE m.deletedAt IS NULL
                  AND LOWER(m.title) LIKE :keyword
                  AND (:status = '' OR m.status = :status)
                """
    )
    Page<MovieAdminListResponse> searchAdminMovies(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Pageable pageable
    );
}

package com.moviemate.backend.repository;

import com.moviemate.backend.dto.response.MovieAdminListResponse;
import com.moviemate.backend.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Integer> {
//    Tìm tất cả phim chưa bị xóa mềm
    Page<Movie> findByDeletedAtIsNull(Pageable pageable);
//  Tìm tất cả phim chưa bị xóa mềm và theo status truyền vào
    Page<Movie> findByStatusAndDeletedAtIsNull(String status, Pageable pageable);
    Optional<Movie> findByMovieIdAndDeletedAtIsNull(Integer movieId);
//    Spring tự hiểu là kiểm tra phim có title đó chưa, và chưa bị xóa mềm.
    boolean existsByTitleIgnoreCaseAndDeletedAtIsNull(String title);
//  Tìm phim theo title, dùng cho validate khi update
//  Dùng optinal nên Spring Data JPA trả về kiểu Optional<Movie> để tránh lỗi null.
    Optional<Movie> findByTitleIgnoreCaseAndDeletedAtIsNull(String title);
    @Query(
            // Projection selects only fields needed by the admin list instead of loading
            // the full Movie entity. countQuery supplies pagination totals.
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
                AND (:keyword IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
                AND (:status IS NULL OR m.status = :status)
                """,
            countQuery = """
                SELECT COUNT(m)
                FROM Movie m
                WHERE m.deletedAt IS NULL
                AND (:keyword IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
                AND (:status IS NULL OR m.status = :status)
                """
    )
    Page<MovieAdminListResponse> searchAdminMovies(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Pageable pageable
    );
}

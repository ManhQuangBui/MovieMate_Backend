package com.moviemate.backend.repository;

import com.moviemate.backend.dto.response.ShowtimeAdminListResponse;
import com.moviemate.backend.dto.response.ShowtimeListResponse;
import com.moviemate.backend.entity.Showtime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ShowtimeRepository extends JpaRepository<Showtime, Integer> {

    @Query("""
        SELECT new com.moviemate.backend.dto.response.ShowtimeListResponse(
            s.showtimeId,
            m.movieId,
            m.title,
            c.cinemaId,
            c.name,
            r.roomId,
            r.name,
            f.formatId,
            f.name,
            s.startAt,
            s.endAt,
            s.basePrice
        )
        FROM Showtime s
        JOIN s.movie m
        JOIN s.room r
        JOIN r.cinema c
        JOIN s.format f
        WHERE m.movieId = :movieId
          AND s.status IN ('scheduled', 'selling')
          AND s.deletedAt IS NULL
          AND m.deletedAt IS NULL
          AND r.deletedAt IS NULL
          AND c.deletedAt IS NULL
          AND s.startAt >= :fromTime
    """)
    Page<ShowtimeListResponse> findMobileShowtimesByMovieId(
            @Param("movieId") Integer movieId,
            @Param("fromTime") LocalDateTime fromTime,
            Pageable pageable
    );

    @Query("""
        SELECT new com.moviemate.backend.dto.response.ShowtimeAdminListResponse(
            s.showtimeId,
            m.movieId,
            m.title,
            c.cinemaId,
            c.name,
            r.roomId,
            r.name,
            f.formatId,
            f.name,
            s.startAt,
            s.endAt,
            s.basePrice,
            s.status
        )
        FROM Showtime s
        JOIN s.movie m
        JOIN s.room r
        JOIN r.cinema c
        JOIN s.format f
        WHERE s.deletedAt IS NULL
          AND (:movieId IS NULL OR m.movieId = :movieId)
          AND (:cinemaId IS NULL OR c.cinemaId = :cinemaId)
          AND (:roomId IS NULL OR r.roomId = :roomId)
          AND (:status IS NULL OR s.status = :status)
    """)
    Page<ShowtimeAdminListResponse> findAdminShowtimes(
            @Param("movieId") Integer movieId,
            @Param("cinemaId") Integer cinemaId,
            @Param("roomId") Integer roomId,
            @Param("status") String status,
            Pageable pageable
    );

    Optional<Showtime> findByShowtimeIdAndDeletedAtIsNull(Integer showtimeId);

    boolean existsByRoom_RoomIdAndStartAtAndDeletedAtIsNull(
            Integer roomId,
            LocalDateTime startAt
    );

    @Query("""
        SELECT COUNT(s) > 0
        FROM Showtime s
        WHERE s.room.roomId = :roomId
          AND s.deletedAt IS NULL
          AND s.showtimeId <> :showtimeId
          AND s.status <> 'cancelled'
          AND s.startAt < :newEndAt
          AND s.endAt > :newStartAt
    """)
    boolean existsOverlappingShowtimeExceptSelf(
            @Param("roomId") Integer roomId,
            @Param("showtimeId") Integer showtimeId,
            @Param("newStartAt") LocalDateTime newStartAt,
            @Param("newEndAt") LocalDateTime newEndAt
    );

    @Query("""
        SELECT COUNT(s) > 0
        FROM Showtime s
        WHERE s.room.roomId = :roomId
          AND s.deletedAt IS NULL
          AND s.status <> 'cancelled'
          AND s.startAt < :newEndAt
          AND s.endAt > :newStartAt
    """)
    boolean existsOverlappingShowtime(
            @Param("roomId") Integer roomId,
            @Param("newStartAt") LocalDateTime newStartAt,
            @Param("newEndAt") LocalDateTime newEndAt
    );

}
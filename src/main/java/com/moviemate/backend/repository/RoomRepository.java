package com.moviemate.backend.repository;

import com.moviemate.backend.dto.response.RoomAdminListResponse;
import com.moviemate.backend.dto.response.RoomListResponse;
import com.moviemate.backend.entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    @Query(
            value = """
                SELECT new com.moviemate.backend.dto.response.RoomListResponse(
                    r.roomId,
                    r.name,
                    rt.name,
                    r.seatingCapacity
                )
                FROM Room r
                JOIN r.roomType rt
                WHERE r.cinema.cinemaId = :cinemaId
                  AND r.status = 'active'
                  AND r.deletedAt IS NULL
            """,
            countQuery = """
                SELECT COUNT(r)
                FROM Room r
                WHERE r.cinema.cinemaId = :cinemaId
                  AND r.status = 'active'
                  AND r.deletedAt IS NULL
            """
    )
    Page<RoomListResponse> findActiveRoomsByCinemaId(
            @Param("cinemaId") Integer cinemaId,
            Pageable pageable
    );

    @Query(
            value = """
                SELECT new com.moviemate.backend.dto.response.RoomAdminListResponse(
                    r.roomId,
                    c.cinemaId,
                    c.name,
                    rt.roomTypeId,
                    rt.name,
                    r.name,
                    r.seatingCapacity,
                    r.status
                )
                FROM Room r
                JOIN r.cinema c
                JOIN r.roomType rt
                WHERE r.deletedAt IS NULL
                  AND (:cinemaId = 0 OR c.cinemaId = :cinemaId)
                  AND (:status = '' OR r.status = :status)
            """,
            countQuery = """
                SELECT COUNT(r)
                FROM Room r
                JOIN r.cinema c
                WHERE r.deletedAt IS NULL
                  AND (:cinemaId = 0 OR c.cinemaId = :cinemaId)
                  AND (:status = '' OR r.status = :status)
            """
    )
    Page<RoomAdminListResponse> findAdminRooms(
            @Param("cinemaId") Integer cinemaId,
            @Param("status") String status,
            Pageable pageable
    );

    Optional<Room> findByRoomIdAndDeletedAtIsNull(Integer roomId);

    boolean existsByCinema_CinemaIdAndNameIgnoreCaseAndDeletedAtIsNull(
            Integer cinemaId,
            String name
    );

    boolean existsByCinema_CinemaIdAndNameIgnoreCaseAndRoomIdNotAndDeletedAtIsNull(
            Integer cinemaId,
            String name,
            Integer roomId
    );
}

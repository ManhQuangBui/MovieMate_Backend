package com.moviemate.backend.repository;

import com.moviemate.backend.dto.response.SeatAdminResponse;
import com.moviemate.backend.dto.response.SeatLayoutResponse;
import com.moviemate.backend.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Integer> {

    @Query("""
        SELECT new com.moviemate.backend.dto.response.SeatLayoutResponse(
            s.seatId,
            s.seatNumber,
            s.seatRow,
            s.seatCol,
            st.typeName,
            st.extraPrice,
            s.status,
            CASE WHEN LOWER(st.typeName) = 'couple' THEN 2 ELSE 1 END
        )
        FROM Seat s
        JOIN s.seatType st
        WHERE s.room.roomId = :roomId
          AND s.deletedAt IS NULL
        ORDER BY s.seatRow ASC, s.seatCol ASC
    """)
    List<SeatLayoutResponse> findLayoutByRoomId(@Param("roomId") Integer roomId);

    @Query("""
        SELECT new com.moviemate.backend.dto.response.SeatAdminResponse(
            s.seatId,
            r.roomId,
            r.name,
            c.cinemaId,
            c.name,
            s.seatNumber,
            s.seatRow,
            s.seatCol,
            st.seatTypeId,
            st.typeName,
            st.extraPrice,
            s.status,
            CASE WHEN LOWER(st.typeName) = 'couple' THEN 2 ELSE 1 END
        )
        FROM Seat s
        JOIN s.room r
        JOIN r.cinema c
        JOIN s.seatType st
        WHERE r.roomId = :roomId
          AND s.deletedAt IS NULL
        ORDER BY s.seatRow ASC, s.seatCol ASC
    """)
    List<SeatAdminResponse> findAdminSeatsByRoomId(@Param("roomId") Integer roomId);
}
package com.moviemate.backend.repository;

import com.moviemate.backend.dto.response.CinemaAdminListResponse;
import com.moviemate.backend.dto.response.CinemaListResponse;
import com.moviemate.backend.entity.Cinema;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CinemaRepository extends JpaRepository<Cinema, Integer> {

    @Query(
            value = """
                SELECT new com.moviemate.backend.dto.response.CinemaListResponse(
                    c.cinemaId,
                    c.name,
                    c.address,
                    c.city
                )
                FROM Cinema c
                WHERE c.status = 'active'
                  AND c.deletedAt IS NULL
            """,
            countQuery = """
                SELECT COUNT(c)
                FROM Cinema c
                WHERE c.status = 'active'
                  AND c.deletedAt IS NULL
            """
    )
    Page<CinemaListResponse> findActiveCinemas(Pageable pageable);

    @Query(
            value = """
                SELECT new com.moviemate.backend.dto.response.CinemaAdminListResponse(
                    c.cinemaId,
                    c.name,
                    c.address,
                    c.city,
                    c.phone,
                    c.status
                )
                FROM Cinema c
                WHERE c.deletedAt IS NULL
                  AND (:status = '' OR c.status = :status)
            """,
            countQuery = """
                SELECT COUNT(c)
                FROM Cinema c
                WHERE c.deletedAt IS NULL
                  AND (:status = '' OR c.status = :status)
            """
    )
    Page<CinemaAdminListResponse> findAdminCinemas(@Param("status") String status, Pageable pageable);

    Optional<Cinema> findByCinemaIdAndStatusAndDeletedAtIsNull(
            Integer cinemaId,
            String status
    );

    Optional<Cinema> findByCinemaIdAndDeletedAtIsNull(Integer cinemaId);

    boolean existsByNameIgnoreCaseAndCityIgnoreCaseAndDeletedAtIsNull(
            String name,
            String city
    );

    boolean existsByNameIgnoreCaseAndCityIgnoreCaseAndCinemaIdNotAndDeletedAtIsNull(
            String name,
            String city,
            Integer cinemaId
    );
}

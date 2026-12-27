package com.moviemate.backend.repository;

import com.moviemate.backend.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoomTypeRepository extends JpaRepository<RoomType, Integer> {

    Optional<RoomType> findByRoomTypeIdAndStatus(
            Integer roomTypeId,
            String status
    );
}
package com.moviemate.backend.repository;

import com.moviemate.backend.entity.Format;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FormatRepository extends JpaRepository<Format, Integer> {

    Optional<Format> findByFormatId(Integer formatId);
}
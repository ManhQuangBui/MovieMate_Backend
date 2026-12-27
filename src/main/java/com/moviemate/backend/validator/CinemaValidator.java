package com.moviemate.backend.validator;

import com.moviemate.backend.dto.request.CinemaRequest;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.repository.CinemaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class CinemaValidator {
    private static final Set<String> VALID_STATUSES =
            Set.of("active", "inactive");

    private final CinemaRepository cinemaRepository;

    public CinemaValidator(CinemaRepository cinemaRepository) {
        this.cinemaRepository = cinemaRepository;
    }

    public void validateCreate(CinemaRequest request) {
        validateStatus(request.getStatus());

        String name = request.getName().trim();
        String city = request.getCity().trim();

        boolean cinemaExists =
                cinemaRepository
                        .existsByNameIgnoreCaseAndCityIgnoreCaseAndDeletedAtIsNull(
                                name,
                                city
                        );

        if (cinemaExists) {
            throw new AppException(
                    "CINEMA_ALREADY_EXISTS",
                    HttpStatus.CONFLICT
            );
        }
    }

    public void validateUpdate(
            Integer cinemaId,
            CinemaRequest request
    ) {
        validateStatus(request.getStatus());

        String name = request.getName().trim();
        String city = request.getCity().trim();

        boolean cinemaExists =
                cinemaRepository
                        .existsByNameIgnoreCaseAndCityIgnoreCaseAndCinemaIdNotAndDeletedAtIsNull(
                                name,
                                city,
                                cinemaId
                        );

        if (cinemaExists) {
            throw new AppException(
                    "CINEMA_ALREADY_EXISTS",
                    HttpStatus.CONFLICT
            );
        }
    }

    public void validateStatus(String status) {
        String normalizedStatus =
                status == null ? null : status.trim().toLowerCase();

        if (normalizedStatus == null
                || !VALID_STATUSES.contains(normalizedStatus)) {
            throw new AppException(
                    "CINEMA_INVALID_STATUS",
                    HttpStatus.BAD_REQUEST
            );
        }
    }

}

package com.moviemate.backend.service.impl;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.common.utils.PageableUtils;
import com.moviemate.backend.common.utils.SoftDeleteUtils;
import com.moviemate.backend.dto.request.CinemaRequest;
import com.moviemate.backend.dto.response.CinemaAdminListResponse;
import com.moviemate.backend.dto.response.CinemaDetailResponse;
import com.moviemate.backend.dto.response.CinemaListResponse;
import com.moviemate.backend.entity.Cinema;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.mapper.CinemaMapper;
import com.moviemate.backend.repository.CinemaRepository;
import com.moviemate.backend.service.CinemaService;
import com.moviemate.backend.validator.CinemaValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class CinemaServiceImpl implements CinemaService {
    private final CinemaRepository cinemaRepository;
    private final CinemaMapper cinemaMapper;
    private final CinemaValidator cinemaValidator;


    public CinemaServiceImpl(CinemaRepository cinemaRepository, CinemaMapper cinemaMapper, CinemaValidator cinemaValidator) {
        this.cinemaRepository = cinemaRepository;
        this.cinemaMapper = cinemaMapper;
        this.cinemaValidator = cinemaValidator;
    }

    @Override
    public PageResponse<CinemaListResponse> getActiveCinemas(Integer page, Integer size) {
        Pageable pageable = PageableUtils.createPageable(
                page,
                size,
                "cinemaId",
                "asc"
        );

        Page<CinemaListResponse> result =
                cinemaRepository.findActiveCinemas(pageable);

        return PageResponse.from(result);
    }




    @Override
    @Transactional
    public CinemaDetailResponse createCinema(CinemaRequest request) {
        cinemaValidator.validateCreate(request);

        Cinema cinema = cinemaMapper.toEntity(request);
        Cinema savedCinema = cinemaRepository.save(cinema);

        return cinemaMapper.toResponse(savedCinema);
    }
    @Override
    public PageResponse<CinemaAdminListResponse> getAdminCinemas(
            Integer page,
            Integer size,
            String status
    ) {
        Pageable pageable = PageableUtils.createPageable(
                page,
                size,
                "cinemaId",
                "desc"
        );

        String safeStatus =
                status == null || status.isBlank()
                        ? ""
                        : status.trim().toLowerCase();

        if (!safeStatus.isEmpty()) {
            cinemaValidator.validateStatus(safeStatus);
        }

        Page<CinemaAdminListResponse> result =
                cinemaRepository.findAdminCinemas(
                        safeStatus,
                        pageable
                );

        return PageResponse.from(result);
    }

    @Override
    @Transactional
    public CinemaDetailResponse updateCinema(Integer cinemaId, CinemaRequest request) {
        Cinema cinema = findUndeletedCinemaById(cinemaId);

        cinemaValidator.validateUpdate(cinemaId, request);

        cinemaMapper.updateEntity(cinema, request);
        Cinema updatedCinema = cinemaRepository.save(cinema);

        return cinemaMapper.toResponse(updatedCinema);
    }

    @Override
    @Transactional
    public void deleteCinema(Integer cinemaId) {
        LocalDateTime now = LocalDateTime.now();
        Cinema cinema = findUndeletedCinemaById(cinemaId);
        // Đổi tên khi xóa mềm để giải phóng unique constraint (name, city) cho phép tạo lại tên cũ.
        cinema.setName(SoftDeleteUtils.buildDeletedName(cinema.getCinemaId(), cinema.getName(), 120));
        cinema.setDeletedAt(now);
        cinema.setUpdatedAt(now);
        cinema.setStatus("inactive");
        cinemaRepository.save(cinema);
    }
    private Cinema findUndeletedCinemaById(Integer cinemaId) {
        return cinemaRepository
                .findByCinemaIdAndDeletedAtIsNull(cinemaId)
                .orElseThrow(() -> new AppException(
                        "CINEMA_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));
    }
}

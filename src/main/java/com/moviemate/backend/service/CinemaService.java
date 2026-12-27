package com.moviemate.backend.service;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.request.CinemaRequest;
import com.moviemate.backend.dto.response.CinemaAdminListResponse;
import com.moviemate.backend.dto.response.CinemaDetailResponse;
import com.moviemate.backend.dto.response.CinemaListResponse;

public interface CinemaService {
    PageResponse<CinemaListResponse> getActiveCinemas(
            Integer page,
            Integer size
    );

    // Xem chi tiết một rạp chưa bị xóa mềm.

    // Admin xem danh sách, bao gồm active và inactive.
    PageResponse<CinemaAdminListResponse> getAdminCinemas(
            Integer page,
            Integer size,
            String status
    );

    // Admin thêm rạp.
    CinemaDetailResponse createCinema(CinemaRequest request);

    // Admin sửa rạp.
    CinemaDetailResponse updateCinema(
            Integer cinemaId,
            CinemaRequest request
    );

    // Admin xóa mềm.
    void deleteCinema(Integer cinemaId);

}

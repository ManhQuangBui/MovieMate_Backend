package com.moviemate.backend.controller;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.config.ApiPaths;
import com.moviemate.backend.dto.request.CinemaRequest;
import com.moviemate.backend.dto.response.CinemaAdminListResponse;
import com.moviemate.backend.dto.response.CinemaDetailResponse;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.service.CinemaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN_CINEMAS)
public class AdminCinemaController {

    private final CinemaService cinemaService;
    private final MessageHelper messageHelper;

    public AdminCinemaController(CinemaService cinemaService, MessageHelper messageHelper) {
        this.cinemaService = cinemaService;
        this.messageHelper = messageHelper;
    }

    @GetMapping
    public PageResponse<CinemaAdminListResponse> getAdminCinemas(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String status
    ) {
        return cinemaService.getAdminCinemas(page, size, status);
    }

    @PostMapping
    public CinemaDetailResponse createCinema(
            @Valid @RequestBody CinemaRequest request
    ) {
        return cinemaService.createCinema(request);
    }

    @PutMapping("/{cinemaId}")
    public CinemaDetailResponse updateCinema(
            @PathVariable Integer cinemaId,
            @Valid @RequestBody CinemaRequest request
    ) {
        return cinemaService.updateCinema(cinemaId, request);
    }

    @DeleteMapping("/{cinemaId}")
    public MessageResponse deleteCinema(
            @PathVariable Integer cinemaId
    ) {
        cinemaService.deleteCinema(cinemaId);

        return new MessageResponse(messageHelper.get("success.cinema.delete"));
    }
}

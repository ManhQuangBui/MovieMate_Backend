package com.moviemate.backend.controller;

import com.moviemate.backend.config.ApiPaths;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.dto.response.CinemaListResponse;
import com.moviemate.backend.service.CinemaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.MOBILE_CINEMAS)
public class CinemaController {

    private final CinemaService cinemaService;

    public CinemaController(CinemaService cinemaService) {
        this.cinemaService = cinemaService;
    }

    @GetMapping
    public PageResponse<CinemaListResponse> getActiveCinemas(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return cinemaService.getActiveCinemas(page, size);
    }
}
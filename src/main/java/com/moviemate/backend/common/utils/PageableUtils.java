package com.moviemate.backend.common.utils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PageableUtils {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 50;

    private PageableUtils() {
    }

    public static Pageable createPageable(Integer page, Integer size, String sortBy, String direction) {
        int safePage = page == null || page < 0 ? DEFAULT_PAGE : page;
        // Limit page size so one request cannot load an unbounded list into memory.
        int safeSize = size == null || size <= 0 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);

        String safeSortBy = sortBy == null || sortBy.isBlank()
                ? "id"
                : sortBy;

        Sort.Direction safeDirection = "asc".equalsIgnoreCase(direction)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(safePage, safeSize, Sort.by(safeDirection, safeSortBy));
    }
}

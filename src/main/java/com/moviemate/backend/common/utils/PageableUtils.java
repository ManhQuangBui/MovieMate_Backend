package com.moviemate.backend.common.utils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PageableUtils {

    private static final int DEFAULT_PAGE = 0;
    private static volatile int defaultSize = 20;
    private static volatile int maxSize = 50;

    private PageableUtils() {
    }

    // Cho phép nạp giá trị phân trang từ cấu hình .env khi ứng dụng khởi động.
    public static void configure(int configuredDefaultSize, int configuredMaxSize) {
        if (configuredMaxSize > 0) {
            maxSize = configuredMaxSize;
        }
        if (configuredDefaultSize > 0) {
            defaultSize = Math.min(configuredDefaultSize, maxSize);
        }
    }

    public static Pageable createPageable(Integer page, Integer size, String sortBy, String direction) {
        int safePage = page == null || page < 0 ? DEFAULT_PAGE : page;
        // Giới hạn size để một request không thể tải danh sách quá lớn vào bộ nhớ.
        int safeSize = size == null || size <= 0 ? defaultSize : Math.min(size, maxSize);

        String safeSortBy = sortBy == null || sortBy.isBlank()
                ? "id"
                : sortBy;

        Sort.Direction safeDirection = "asc".equalsIgnoreCase(direction)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(safePage, safeSize, Sort.by(safeDirection, safeSortBy));
    }
}

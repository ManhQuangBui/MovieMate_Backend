package com.moviemate.backend.config;

import java.util.Set;

/**
 * Nguồn duy nhất cho toàn bộ đường dẫn API của backend.
 * Dùng chung giữa Controller, SecurityConfig, CorsConfig và JwtAuthenticationFilter
 * để tránh hardcode lặp lại hoặc lệch danh sách endpoint public.
 */
public final class ApiPaths {

    private ApiPaths() {
    }

    public static final String API_PREFIX = "/api";
    public static final String API_ALL = API_PREFIX + "/**";

    // --- Mobile ---
    public static final String MOBILE_PREFIX = API_PREFIX + "/mobile";
    public static final String MOBILE_AUTH = MOBILE_PREFIX + "/auth";
    public static final String MOBILE_AUTH_LOGIN = MOBILE_AUTH + "/login";
    public static final String MOBILE_AUTH_REGISTER = MOBILE_AUTH + "/register";
    public static final String MOBILE_AUTH_FORGOT_PASSWORD = MOBILE_AUTH + "/forgot-password";
    public static final String MOBILE_AUTH_RESET_PASSWORD = MOBILE_AUTH + "/reset-password";

    public static final String MOBILE_USERS = MOBILE_PREFIX + "/users";
    public static final String MOBILE_MOVIES = MOBILE_PREFIX + "/movies";
    public static final String MOBILE_CINEMAS = MOBILE_PREFIX + "/cinemas";
    public static final String MOBILE_CINEMA_ROOMS = MOBILE_CINEMAS + "/{cinemaId}/rooms";
    public static final String MOBILE_ROOM_SEATS = MOBILE_PREFIX + "/rooms/{roomId}/seats";

    // --- Admin ---
    public static final String ADMIN_PREFIX = API_PREFIX + "/admin";
    public static final String ADMIN_AUTH = ADMIN_PREFIX + "/auth";
    public static final String ADMIN_AUTH_LOGIN = ADMIN_AUTH + "/login";
    public static final String ADMIN_AUTH_FORGOT_PASSWORD = ADMIN_AUTH + "/forgot-password";
    public static final String ADMIN_AUTH_RESET_PASSWORD = ADMIN_AUTH + "/reset-password";
    public static final String ADMIN_AUTH_ME = ADMIN_AUTH + "/me";

    public static final String ADMIN_USERS = ADMIN_PREFIX + "/users";
    public static final String ADMIN_ROLES = ADMIN_PREFIX + "/roles";
    public static final String ADMIN_PERMISSIONS = ADMIN_PREFIX + "/permissions";
    public static final String ADMIN_MOVIES = ADMIN_PREFIX + "/movies";
    public static final String ADMIN_CINEMAS = ADMIN_PREFIX + "/cinemas";
    public static final String ADMIN_ROOMS = ADMIN_PREFIX + "/rooms";
    public static final String ADMIN_ROOM_SEATS = ADMIN_ROOMS + "/{roomId}/seats";

    // --- Staff ---
    public static final String STAFF_PREFIX = API_PREFIX + "/staff";

    // --- Public endpoints dùng chung cho SecurityConfig & JwtAuthenticationFilter ---
    public static final String[] PUBLIC_AUTH_POST_ENDPOINTS = {
            MOBILE_AUTH_LOGIN,
            MOBILE_AUTH_REGISTER,
            MOBILE_AUTH_FORGOT_PASSWORD,
            MOBILE_AUTH_RESET_PASSWORD,
            ADMIN_AUTH_LOGIN,
            ADMIN_AUTH_FORGOT_PASSWORD,
            ADMIN_AUTH_RESET_PASSWORD
    };

    public static final Set<String> PUBLIC_AUTH_POST_SET = Set.of(PUBLIC_AUTH_POST_ENDPOINTS);

    public static final String[] PUBLIC_MOBILE_GET_PATTERNS = {
            MOBILE_MOVIES + "/**",
            MOBILE_CINEMAS + "/**",
            MOBILE_PREFIX + "/rooms/*/seats"
    };
}

package com.moviemate.backend;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.config.I18nConfig;
import com.moviemate.backend.config.SecurityConfig;
import com.moviemate.backend.controller.AdminAuthController;
import com.moviemate.backend.controller.AdminMovieController;
import com.moviemate.backend.controller.AdminUserController;
import com.moviemate.backend.controller.AuthController;
import com.moviemate.backend.controller.MovieController;
import com.moviemate.backend.controller.UserController;
import com.moviemate.backend.dto.response.MovieAdminListResponse;
import com.moviemate.backend.dto.response.MovieListResponse;
import com.moviemate.backend.dto.response.UserProfileResponse;
import com.moviemate.backend.security.CustomUserDetailsService;
import com.moviemate.backend.security.JwtAuthenticationFilter;
import com.moviemate.backend.security.JwtService;
import com.moviemate.backend.security.RestAccessDeniedHandler;
import com.moviemate.backend.security.RestAuthenticationEntryPoint;
import com.moviemate.backend.service.AuthService;
import com.moviemate.backend.service.MovieService;
import com.moviemate.backend.service.UserService;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        AdminAuthController.class,
        AdminMovieController.class,
        AdminUserController.class,
        MovieController.class,
        UserController.class
})
@Import({
        I18nConfig.class,
        MessageHelper.class,
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class
})
class SecurityConfigTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private MovieService movieService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @BeforeEach
    void setUp() {
        PageResponse<MovieListResponse> publicPage =
                new PageResponse<>(List.of(), 0, 20, 0, 0, false, false);
        PageResponse<MovieAdminListResponse> adminPage =
                new PageResponse<>(List.of(), 0, 20, 0, 0, false, false);

        when(movieService.getAllMovies(0, 20)).thenReturn(publicPage);
        when(movieService.getAdminMovies(0, 20, null, null)).thenReturn(adminPage);
        when(userService.getMyProfile("user@example.com"))
                .thenReturn(new UserProfileResponse(
                        1,
                        "Nguyen Van A",
                        "user@example.com",
                        "0123456789",
                        LocalDate.of(2005, 1, 1),
                        null
                ));
    }

    @Test
    void mobileLoginIsPublic() throws Exception {
        mockMvc.perform(post("/api/mobile/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void adminLoginIsPublic() throws Exception {
        mockMvc.perform(post("/api/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void publicMoviesDoNotRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/mobile/movies")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    void missingTokenReturnsConsistentUnauthorizedResponse() throws Exception {
        mockMvc.perform(get("/api/admin/movies")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_UNAUTHORIZED"));
    }

    @Test
    void malformedTokenReturnsUnauthorizedInsteadOfServerError() throws Exception {
        when(jwtService.extractEmail("invalid-token"))
                .thenThrow(new MalformedJwtException("invalid"));

        mockMvc.perform(get("/api/admin/movies")
                        .header("Authorization", "Bearer invalid-token")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_UNAUTHORIZED"));
    }

    @Test
    void userCannotAccessAdminMovieApi() throws Exception {
        mockMvc.perform(get("/api/admin/movies")
                        .with(user("user@example.com").roles("CUSTOMER"))
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("AUTH_FORBIDDEN"));
    }

    @Test
    void staffCanAccessAdminMovieApi() throws Exception {
        mockMvc.perform(get("/api/admin/movies")
                        .with(user("staff@example.com").authorities(new SimpleGrantedAuthority("SHOWTIME_MANAGE")))
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    void staffCannotDeleteUsers() throws Exception {
        mockMvc.perform(delete("/api/admin/users/10")
                        .with(user("staff@example.com").authorities(new SimpleGrantedAuthority("SHOWTIME_MANAGE"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("AUTH_FORBIDDEN"));
    }

    @Test
    void userCanViewOwnProfile() throws Exception {
        mockMvc.perform(get("/api/mobile/users/me")
                        .with(user("user@example.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.role").doesNotExist())
                .andExpect(jsonPath("$.status").doesNotExist());
    }

    @Test
    void profileRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/mobile/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_UNAUTHORIZED"));
    }

    @Test
    void adminCannotUseMobileUserProfileApi() throws Exception {
        mockMvc.perform(get("/api/mobile/users/me")
                        .with(user("admin@example.com").roles("SUPER_ADMIN")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("AUTH_FORBIDDEN"));
    }

    @Test
    void adminCanDeleteUsers() throws Exception {
        doNothing().when(userService).softDeleteUser(10);

        mockMvc.perform(delete("/api/admin/users/10")
                        .with(user("admin@example.com").authorities(new SimpleGrantedAuthority("USER_MANAGE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }
}

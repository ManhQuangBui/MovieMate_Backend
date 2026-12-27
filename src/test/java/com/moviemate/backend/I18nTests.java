package com.moviemate.backend;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.config.I18nConfig;
import com.moviemate.backend.config.SecurityConfig;
import com.moviemate.backend.controller.AdminUserController;
import com.moviemate.backend.controller.AuthController;
import com.moviemate.backend.controller.MovieController;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.security.CustomUserDetailsService;
import com.moviemate.backend.security.JwtAuthenticationFilter;
import com.moviemate.backend.security.JwtService;
import com.moviemate.backend.security.RestAccessDeniedHandler;
import com.moviemate.backend.security.RestAuthenticationEntryPoint;
import com.moviemate.backend.service.AuthService;
import com.moviemate.backend.service.MovieService;
import com.moviemate.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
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
        AdminUserController.class,
        MovieController.class
})
@Import({
        I18nConfig.class,
        MessageHelper.class,
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class
})
class I18nTests {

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

    @Test
    void validationErrorDefaultsToVietnamese() throws Exception {
        mockMvc.perform(post("/api/mobile/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\",\"password\":\"123456\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message", containsString("Email không được để trống")));
    }

    @Test
    void validationErrorTranslatesToEnglishViaHeader() throws Exception {
        mockMvc.perform(post("/api/mobile/auth/login")
                        .header("Accept-Language", "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\",\"password\":\"123456\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message", containsString("Email must not be blank")));
    }

    @Test
    void appExceptionTranslatesViaHeaderAndQueryParam() throws Exception {
        when(movieService.getMovieById(999))
                .thenThrow(new AppException("MOVIE_NOT_FOUND", HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/mobile/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("MOVIE_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Không tìm thấy phim"));

        mockMvc.perform(get("/api/mobile/movies/999")
                        .header("Accept-Language", "en-US"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie not found"));

        // Query param ?lang ưu tiên hơn header Accept-Language
        mockMvc.perform(get("/api/mobile/movies/999")
                        .header("Accept-Language", "en")
                        .param("lang", "vi"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Không tìm thấy phim"));
    }

    @Test
    void securityUnauthorizedAndForbiddenTranslateProperly() throws Exception {
        mockMvc.perform(delete("/api/admin/users/10"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Yêu cầu đăng nhập để truy cập tài nguyên này"));

        mockMvc.perform(delete("/api/admin/users/10")
                        .header("Accept-Language", "en"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication is required"));

        mockMvc.perform(delete("/api/admin/users/10")
                        .param("lang", "en")
                        .with(user("staff@example.com").authorities(new SimpleGrantedAuthority("SHOWTIME_MANAGE"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("AUTH_FORBIDDEN"))
                .andExpect(jsonPath("$.message").value("You do not have permission to access this resource"));
    }

    @Test
    void successMessageTranslatesAndUnsupportedLocaleFallsBackToVietnamese() throws Exception {
        doNothing().when(userService).softDeleteUser(10);

        mockMvc.perform(delete("/api/admin/users/10")
                        .header("Accept-Language", "en")
                        .with(user("admin@example.com").authorities(new SimpleGrantedAuthority("USER_MANAGE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted successfully"));

        mockMvc.perform(delete("/api/admin/users/10")
                        .header("Accept-Language", "fr")
                        .with(user("admin@example.com").authorities(new SimpleGrantedAuthority("USER_MANAGE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Xóa người dùng thành công"));
    }
}

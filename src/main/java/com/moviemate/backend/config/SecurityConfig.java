package com.moviemate.backend.config;

import com.moviemate.backend.security.JwtAuthenticationFilter;
import com.moviemate.backend.security.RestAccessDeniedHandler;
import com.moviemate.backend.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .cors(Customizer.withDefaults())

                .sessionManagement(session ->
                        // JWT được gửi theo từng request nên server không cần lưu session đăng nhập.
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        // Request OPTIONS dùng để kiểm tra CORS nên không được yêu cầu JWT.
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/mobile/auth/login",
                                "/api/mobile/auth/register",
                                "/api/mobile/auth/forgot-password",
                                "/api/mobile/auth/reset-password",
                                "/api/admin/auth/login",
                                "/api/admin/auth/forgot-password",
                                "/api/admin/auth/reset-password"
                        ).permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/mobile/movies/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/mobile/cinemas/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/mobile/rooms/*/seats").permitAll()



                        .requestMatchers("/api/mobile/users/**").hasRole("CUSTOMER")


                        .requestMatchers(HttpMethod.GET, "/api/admin/auth/me").authenticated()


                        // hasRole("ADMIN") sẽ kiểm tra authority ROLE_ADMIN. Database vẫn lưu
                                // Cụm quản lý người dùng & phân quyền
                                .requestMatchers("/api/admin/users/**").hasAuthority("USER_MANAGE")
                                .requestMatchers("/api/admin/roles/**").hasAuthority("USER_MANAGE")
                                .requestMatchers("/api/admin/permissions/**").hasAuthority("USER_MANAGE")
                                // Phim: quản lý lịch chiếu cũng cần GET danh sách phim để xếp suất
                                .requestMatchers(HttpMethod.GET, "/api/admin/movies/**")
                                .hasAnyAuthority("MOVIE_MANAGE", "SHOWTIME_MANAGE")
                                .requestMatchers("/api/admin/movies/**").hasAuthority("MOVIE_MANAGE")
                                // Rạp, phòng, ghế: nhân viên xếp lịch / bán vé / soát vé cần GET; chỉ CINEMA_MANAGE được sửa
                                .requestMatchers(HttpMethod.GET, "/api/admin/cinemas/**", "/api/admin/rooms/**")
                                .hasAnyAuthority("CINEMA_MANAGE", "SHOWTIME_MANAGE", "POS_SELL", "TICKET_SCAN")
                                .requestMatchers("/api/admin/cinemas/**", "/api/admin/rooms/**")
                                .hasAuthority("CINEMA_MANAGE")
                                // Fallback: mọi endpoint /api/admin/** khác mặc định chỉ SUPER_ADMIN
                                .requestMatchers("/api/admin/**").hasRole("SUPER_ADMIN")
                                .requestMatchers("/api/staff/**")
                                .hasAnyAuthority("POS_SELL", "CONCESSION_REDEEM", "TICKET_SCAN", "SHIFT_MANAGE", "CHAT_REPLY", "SHOWTIME_MANAGE")

                        .anyRequest().authenticated()
                )

                .exceptionHandling(exceptions -> exceptions
                        // Chưa đăng nhập hoặc token sai trả 401; đúng token nhưng sai role trả 403.
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .addFilterBefore(
                        // Tạo Authentication từ JWT trước khi Spring kiểm tra quyền của endpoint.
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

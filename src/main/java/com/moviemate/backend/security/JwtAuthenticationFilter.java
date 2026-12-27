package com.moviemate.backend.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Set<String> PUBLIC_AUTH_ENDPOINTS = Set.of(
            "/api/mobile/auth/login",
            "/api/mobile/auth/register",
            "/api/mobile/auth/forgot-password",
            "/api/mobile/auth/reset-password",
            "/api/admin/auth/login",
            "/api/admin/auth/forgot-password",
            "/api/admin/auth/reset-password"
    );

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService customUserDetailsService
    ) {
        this.jwtService = jwtService;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        // Endpoint public không cần đọc JWT. Việc này cũng tránh token cũ hoặc token sai
        // vô tình chặn login, reset mật khẩu hoặc API xem phim công khai.
        return HttpMethod.OPTIONS.name().equals(method)
                || (HttpMethod.POST.name().equals(method) && PUBLIC_AUTH_ENDPOINTS.contains(path))
                || (HttpMethod.GET.name().equals(method) && path.startsWith("/api/mobile/movies"));
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Không trả 401 ngay tại filter. Endpoint public vẫn được đi tiếp, còn endpoint
            // cần đăng nhập sẽ được RestAuthenticationEntryPoint trả JSON 401 thống nhất.
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String jwt = authHeader.substring(7);
            String email = jwtService.extractEmail(jwt);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

                if (jwtService.isTokenValid(jwt, userDetails) && userDetails.isAccountNonLocked() && userDetails.isEnabled()) {
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authenticationToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                }
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            // Token sai hoặc hết hạn có nghĩa là chưa xác thực, không phải lỗi server.
            // Endpoint cần đăng nhập sau đó sẽ trả response JSON 401 chuẩn.
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}

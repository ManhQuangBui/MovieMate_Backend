package com.moviemate.backend.config;

import com.moviemate.backend.security.JwtAuthenticationFilter;
import com.moviemate.backend.security.RestAccessDeniedHandler;
import com.moviemate.backend.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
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
                        // JWT is sent on every request, so the server does not keep login sessions.
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        // Browser/mobile CORS preflight must not require a JWT.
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

                        .requestMatchers("/api/mobile/auth/me").hasRole("USER")

                        .requestMatchers("/api/admin/users/**").hasRole("ADMIN")

                        // hasRole("ADMIN") checks for authority ROLE_ADMIN. The database can still
                        // store "admin" because CustomUserDetailsService adds the ROLE_ prefix.
                        .requestMatchers("/api/admin/movies/**").hasAnyRole("ADMIN", "STAFF")

                        // Keep broad matchers after specific ones because Spring uses the first match.
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        .requestMatchers("/api/staff/**").hasAnyRole("ADMIN", "STAFF")

                        .anyRequest().authenticated()
                )

                .exceptionHandling(exceptions -> exceptions
                        // No valid login -> 401; logged in but wrong role -> 403.
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .addFilterBefore(
                        // Build Authentication from the JWT before Spring checks endpoint roles.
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

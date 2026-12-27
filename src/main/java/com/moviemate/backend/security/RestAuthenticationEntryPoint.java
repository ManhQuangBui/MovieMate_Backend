package com.moviemate.backend.security;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;
    private final MessageHelper messageHelper;

    public RestAuthenticationEntryPoint(ObjectMapper objectMapper, MessageHelper messageHelper) {
        this.objectMapper = objectMapper;
        this.messageHelper = messageHelper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        // Lỗi Security xảy ra trước GlobalExceptionHandler, vì vậy phải tự ghi
        // ErrorResponse dạng JSON tại đây và tự resolve locale từ request.
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                "AUTH_UNAUTHORIZED",
                messageHelper.get("error.AUTH_UNAUTHORIZED", request)
        );

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), error);
    }
}

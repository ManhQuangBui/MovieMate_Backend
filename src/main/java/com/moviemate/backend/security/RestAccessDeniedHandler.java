package com.moviemate.backend.security;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final MessageHelper messageHelper;

    public RestAccessDeniedHandler(ObjectMapper objectMapper, MessageHelper messageHelper) {
        this.objectMapper = objectMapper;
        this.messageHelper = messageHelper;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException {
        // Đoạn này xử lý tài khoản đã đăng nhập nhưng không đủ quyền.
        // Trường hợp này phải trả 403; thiếu hoặc sai token sẽ trả 401.
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FORBIDDEN.value(),
                "AUTH_FORBIDDEN",
                messageHelper.get("error.AUTH_FORBIDDEN", request)
        );

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), error);
    }
}

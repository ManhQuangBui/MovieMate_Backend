package com.moviemate.backend.common.i18n;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

@Component
public class MessageHelper {

    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    public MessageHelper(MessageSource messageSource, LocaleResolver localeResolver) {
        this.messageSource = messageSource;
        this.localeResolver = localeResolver;
    }

    // Dùng trong Controller, Service, Mapper, GlobalExceptionHandler (nơi LocaleContextHolder đã có locale).
    public String get(String key, Object... args) {
        return getMessage(key, LocaleContextHolder.getLocale(), args);
    }

    // Dùng trong Security Filter / Handler (chạy trước DispatcherServlet nên cần tự resolve từ request).
    public String get(String key, HttpServletRequest request, Object... args) {
        Locale locale = localeResolver.resolveLocale(request);
        return getMessage(key, locale, args);
    }

    // Trả về null nếu key không tồn tại trong file messages_*.properties.
    public String resolveOrNull(String key, Object... args) {
        if (key == null || key.isBlank()) {
            return null;
        }
        return messageSource.getMessage(key, args, null, LocaleContextHolder.getLocale());
    }

    private String getMessage(String key, Locale locale, Object... args) {
        try {
            return messageSource.getMessage(key, args, locale);
        } catch (NoSuchMessageException ex) {
            return key;
        }
    }
}

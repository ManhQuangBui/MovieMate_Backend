package com.moviemate.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.NonNull;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

public class RequestLocaleResolver extends AcceptHeaderLocaleResolver {

    public static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi");
    public static final List<Locale> SUPPORTED_LOCALES = List.of(
            DEFAULT_LOCALE,
            Locale.forLanguageTag("en")
    );

    private final Locale configuredDefaultLocale;

    public RequestLocaleResolver() {
        this(DEFAULT_LOCALE);
    }

    public RequestLocaleResolver(Locale defaultLocale) {
        this.configuredDefaultLocale = isSupported(defaultLocale) ? defaultLocale : DEFAULT_LOCALE;
        setDefaultLocale(this.configuredDefaultLocale);
        setSupportedLocales(SUPPORTED_LOCALES);
    }

    @Override
    public @NonNull Locale resolveLocale(@NonNull HttpServletRequest request) {
        // Ưu tiên query param ?lang=vi hoặc ?lang=en (tiện test nhanh bằng Postman / trình duyệt).
        String langParam = request.getParameter("lang");
        Locale fromParam = matchSupportedLocale(langParam);
        if (fromParam != null) {
            return fromParam;
        }

        // Nếu không có ?lang, đọc header Accept-Language (chuẩn REST).
        String acceptLanguage = request.getHeader("Accept-Language");
        Locale fromHeader = matchSupportedLocale(acceptLanguage);
        if (fromHeader != null) {
            return fromHeader;
        }

        return configuredDefaultLocale;
    }

    private boolean isSupported(Locale locale) {
        if (locale == null) {
            return false;
        }
        return SUPPORTED_LOCALES.stream()
                .anyMatch(supported -> supported.getLanguage().equalsIgnoreCase(locale.getLanguage()));
    }

    private Locale matchSupportedLocale(String languageHeader) {
        if (languageHeader == null || languageHeader.isBlank()) {
            return null;
        }

        try {
            List<Locale.LanguageRange> ranges = Locale.LanguageRange.parse(languageHeader);
            Locale matched = Locale.lookup(ranges, SUPPORTED_LOCALES);
            if (matched != null) {
                return matched;
            }
        } catch (IllegalArgumentException ignored) {
            // Bỏ qua header sai cú pháp và fallback về ngôn ngữ mặc định.
        }

        return null;
    }
}

package com.moviemate.backend.config;

import com.moviemate.backend.common.utils.PageableUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Configuration
public class I18nConfig {

    private final Locale defaultLocale;

    public I18nConfig(
            @Value("${app.i18n.default-locale:vi}") String defaultLocaleTag,
            @Value("${app.pagination.default-size:20}") int defaultPageSize,
            @Value("${app.pagination.max-size:50}") int maxPageSize
    ) {
        this.defaultLocale = Locale.forLanguageTag(defaultLocaleTag);
        PageableUtils.configure(defaultPageSize, maxPageSize);
    }

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:i18n/messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        messageSource.setDefaultLocale(defaultLocale);
        // Không fallback theo ngôn ngữ hệ điều hành để tránh lệch vi/en giữa các máy.
        messageSource.setFallbackToSystemLocale(false);
        messageSource.setUseCodeAsDefaultMessage(true);
        return messageSource;
    }

    @Bean
    public LocaleResolver localeResolver() {
        return new RequestLocaleResolver(defaultLocale);
    }

    @Bean
    public LocalValidatorFactoryBean getValidator(MessageSource messageSource) {
        LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();
        // Gắn MessageSource để các annotation @NotBlank(message = "{...}") tự dịch theo locale.
        validatorFactoryBean.setValidationMessageSource(messageSource);
        return validatorFactoryBean;
    }
}

package com.coldchain.storage.platform.u20241i469.shared.infrastructure.i18n.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Configures locale resolution for REST requests using the {@code Accept-Language} header.
 * Supports English ({@code en}, {@code en-US}) and Spanish ({@code es}, {@code es-PE}),
 * defaulting to English.
 */
@Configuration
public class LocaleConfiguration {

    /**
     * Creates the {@link LocaleResolver} bean backed by {@link AcceptHeaderLocaleResolver}.
     *
     * @return configured locale resolver
     */
    @Bean
    public LocaleResolver localeResolver() {
        var resolver = new AcceptHeaderLocaleResolver();
        resolver.setDefaultLocale(Locale.ENGLISH);
        resolver.setSupportedLocales(List.of(
                Locale.ENGLISH,
                Locale.US,
                Locale.forLanguageTag("es"),
                Locale.forLanguageTag("es-PE")
        ));
        return resolver;
    }
}

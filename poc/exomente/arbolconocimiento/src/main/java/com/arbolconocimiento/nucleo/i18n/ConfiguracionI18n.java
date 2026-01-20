package com.arbolconocimiento.nucleo.i18n;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.time.Duration;
import java.util.Locale;

@Configuration
public class ConfiguracionI18n implements WebMvcConfigurer {

    @Bean
    public MessageSource messageSource() {
        var source = new ResourceBundleMessageSource();
        // Define la ubicación de los archivos de propiedades (src/main/resources/i18n/messages)
        source.setBasename("i18n/messages");
        source.setDefaultEncoding("UTF-8");
        source.setUseCodeAsDefaultMessage(true);
        return source;
    }

    @Bean
    public LocaleResolver localeResolver() {
        // Usa cookies para persistir el idioma del usuario
        var resolver = new CookieLocaleResolver("idioma_app");
        resolver.setDefaultLocale(new Locale("es"));
        resolver.setCookieMaxAge(Duration.ofDays(365));
        resolver.setCookiePath("/");
        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        // Permite cambiar el idioma con un parámetro ?idioma=en
        var interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("idioma");
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
package com.arbolconocimiento.nucleo.i18n;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;

@Component
public class Localizador {

    private final MessageSource messageSource;

    public Localizador(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String t(String clave, Object... args) {
        Locale locale = obtenerLocaleActual();
        try {
            return messageSource.getMessage(clave, args, locale);
        } catch (Exception e) {
            return clave; // Fallback si no encuentra la clave
        }
    }
    
    public String obtenerIdiomaActual() {
        return obtenerLocaleActual().getLanguage();
    }

    private Locale obtenerLocaleActual() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
            if (request.getCookies() != null) {
                for (Cookie cookie : request.getCookies()) {
                    if ("idioma_app".equals(cookie.getName())) {
                        return new Locale(cookie.getValue());
                    }
                }
            }
        } catch (Exception e) {
            // Ignorar si no estamos en un contexto web válido o error de lectura
        }
        return new Locale("es"); // Default
    }
}
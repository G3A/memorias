package com.example.workflow.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class HtmxInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Si es una solicitud HTMX, agrega un encabezado en la respuesta
        if ("true".equals(request.getHeader("HX-Request"))) {
            response.addHeader("HX-Content", "true");
        }
        return true;
    }
}
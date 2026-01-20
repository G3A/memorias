package com.example.acceptance.drivers.http;

import java.util.Map;
import java.util.Optional;

/**
 * Wrapper inmutable para respuestas HTTP.
 * Abstrae los detalles de la librería HTTP usada.
 */
public record HttpResponse(
    int statusCode,
    Map<String, Object> body,
    Map<String, String> headers
) {
    
    public boolean isSuccessful() {
        return statusCode >= 200 && statusCode < 300;
    }
    
    public boolean isClientError() {
        return statusCode >= 400 && statusCode < 500;
    }
    
    public boolean isServerError() {
        return statusCode >= 500;
    }
    
    @SuppressWarnings("unchecked")
    public <T> Optional<T> getBodyValue(String path) {
        String[] parts = path.split("\\.");
        Object current = body;
        
        for (String part : parts) {
            if (current instanceof Map) {
                current = ((Map<String, Object>) current).get(part);
            } else {
                return Optional.empty();
            }
        }
        
        return Optional.ofNullable((T) current);
    }
    
    public Optional<String> getError() {
        return getBodyValue("error");
    }
}
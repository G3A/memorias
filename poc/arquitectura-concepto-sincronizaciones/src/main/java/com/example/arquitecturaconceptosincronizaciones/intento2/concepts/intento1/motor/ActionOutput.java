package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor;

import java.util.Map;

public record ActionOutput(Map<String, Object> data, String error) {
    public boolean isSuccess() {
        return error == null;
    }
}

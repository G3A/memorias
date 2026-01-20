package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core;

import java.util.Map;
import java.util.UUID;

public record Action(
    UUID id,
    String conceptName,
    String actionName,
    Map<String, Object> input,
    UUID flowId
) {
    public static Action create(String concept, String action, Map<String, Object> input, UUID flowId) {
        return new Action(UUID.randomUUID(), concept, action, input, flowId);
    }
}
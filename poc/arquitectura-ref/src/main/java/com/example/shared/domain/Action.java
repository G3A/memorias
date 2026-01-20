package com.example.shared.domain;

import java.util.Map;
import java.util.UUID;

/**
 * Representa una acción a ejecutar o ejecutada.
 * Inmutable para garantizar integridad del registro de acciones.
 */
public record Action(
    UUID id,
    String conceptName,
    String actionName,
    Map<String, Object> input,
    UUID flowId
) {
    public static Action create(String concept, String action, Map<String, Object> input, UUID flowId) {
        return new Action(UUID.randomUUID(), concept, action, Map.copyOf(input), flowId);
    }
}
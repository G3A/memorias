package com.example.conceptos.nucleo.sincronizacion;

import java.time.Instant;
import java.util.*;

/**
 * Registro inmutable de una acción ejecutada.
 * Contiene procedencia para debugging.
 */
public record RegistroAccion(
    UUID id,
    UUID flujoId,                    // Token de flujo (Sección 6.3)
    String concepto,                 // ej: "Password"
    String accion,                   // ej: "validar"
    Map<String, Object> entrada,     // Argumentos nombrados
    Map<String, Object> salida,      // Resultado
    boolean esExito,
    Instant timestamp,
    UUID sincronizacionOrigen,       // Procedencia (Sección 6.6)
    Set<UUID> accionesPredecesoras   // Para rastreo causal
) {
    public RegistroAccion {
        entrada = Map.copyOf(entrada);
        salida = salida != null ? Map.copyOf(salida) : new HashMap<>();
        accionesPredecesoras = Set.copyOf(accionesPredecesoras);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id = UUID.randomUUID();
        private UUID flujoId;
        private String concepto;
        private String accion;
        private Map<String, Object> entrada = new HashMap<>();
        private Map<String, Object> salida = new HashMap<>();
        private boolean esExito;
        private Instant timestamp = Instant.now();
        private UUID sincronizacionOrigen;
        private Set<UUID> accionesPredecesoras = new HashSet<>();

        public Builder flujoId(UUID flujoId) { this.flujoId = flujoId; return this; }
        public Builder concepto(String concepto) { this.concepto = concepto; return this; }
        public Builder accion(String accion) { this.accion = accion; return this; }
        public Builder entrada(Map<String, Object> entrada) { this.entrada = entrada; return this; }
        public Builder salida(Map<String, Object> salida) { this.salida = salida; return this; }
        public Builder esExito(boolean esExito) { this.esExito = esExito; return this; }
        public Builder sincronizacionOrigen(UUID id) { this.sincronizacionOrigen = id; return this; }
        public Builder predecesor(UUID id) { this.accionesPredecesoras.add(id); return this; }

        public RegistroAccion build() {
            return new RegistroAccion(id, flujoId, concepto, accion, entrada, salida,
                                    esExito, timestamp, sincronizacionOrigen, accionesPredecesoras);
        }
    }
}
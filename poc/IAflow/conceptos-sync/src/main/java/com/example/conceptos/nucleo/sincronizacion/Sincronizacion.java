package com.example.conceptos.nucleo.sincronizacion;

import java.util.*;

/**
 * Define una sincronización entre conceptos.
 *
 * 🏗️ ARQUITECTO: Provee esta interfaz y el DSL.
 * 🤖 IA: Genera implementaciones desde prompts.
 * 👨‍💻 DEV: Revisa y ajusta las sincronizaciones generadas.
 */
public interface Sincronizacion {

    /** Identificador único de esta sincronización */
    UUID id();

    /** Nombre descriptivo para debugging */
    String nombre();

    /**
     * Cláusula WHEN: ¿Qué completaciones disparan esta sync?
     * Retorna los patrones que deben coincidir.
     */
    List<PatronAccion> when();

    /**
     * Cláusula WHERE: Consultas adicionales al estado.
     * @param bindings Variables enlazadas desde WHEN
     * @return Lista de bindings extendidos (puede ser múltiple)
     */
    default List<Map<String, Object>> where(Map<String, Object> bindings) {
        return List.of(bindings); // Por defecto, pasa los bindings sin cambio
    }

    /**
     * Cláusula THEN: ¿Qué acciones invocar?
     * @param bindings Variables enlazadas desde WHEN + WHERE
     * @return Acciones a ejecutar
     */
    List<InvocacionAccion> then(Map<String, Object> bindings);

    /** Patrón para coincidir acciones completadas */
    record PatronAccion(
        String concepto,
        String accion,
        Map<String, Object> entradaEsperada,  // Valores fijos o null=variable
        Map<String, String> bindingsEntrada,   // Nombre campo -> nombre variable
        Map<String, String> bindingsSalida,    // Nombre campo -> nombre variable
        Boolean requiereExito                  // null=cualquiera, true=solo éxito, false=solo error
    ) {}

    /** Invocación de acción a ejecutar */
    record InvocacionAccion(
        String concepto,
        String accion,
        Map<String, Object> argumentos
    ) {}
}
package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core;

import java.util.Map;

/**
 * Un Concept es un servicio independiente con un propósito bien definido.
 * No puede acceder al estado ni acciones de otros conceptos.
 */
public interface Concept {
    String getName();
    ActionResult execute(String actionName, Map<String, Object> input);
}
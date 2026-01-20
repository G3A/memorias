package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor;

import java.util.Map;

// 2. Interfaz de Concepto
// Un concepto es una caja negra que recibe inputs y devuelve outputs.
public interface Concept {
    String getName();

    ActionOutput execute(String actionName, Map<String, Object> args);
}

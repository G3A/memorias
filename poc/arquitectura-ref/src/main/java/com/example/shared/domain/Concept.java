package com.example.shared.domain;

import java.util.Map;

/**
 * Un Concept es la unidad fundamental de funcionalidad en el dominio.
 * 
 * Principios DDD aplicados:
 * - Cada Concept es un Aggregate Root independiente
 * - Encapsula su propio estado y comportamiento
 * - No tiene dependencias de otros Concepts
 * - Las interacciones se manejan via Synchronizations (Application Layer)
 */
public interface Concept {
    
    /**
     * @return Nombre único del concepto
     */
    String getName();
    
    /**
     * Ejecuta una acción del concepto.
     * 
     * @param actionName Nombre de la acción a ejecutar
     * @param input Parámetros de entrada
     * @return Resultado de la acción (Success o Failure)
     */
    ActionResult execute(String actionName, Map<String, Object> input);
}
package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor;

import java.util.function.Consumer;
import java.util.function.Predicate;

// 3. Regla de Sincronización
// "Cuando pase X (predicate), haz Y (consumer)"
public record SyncRule(String name, Predicate<ActionEvent> when, Consumer<ActionEvent> then) {
}

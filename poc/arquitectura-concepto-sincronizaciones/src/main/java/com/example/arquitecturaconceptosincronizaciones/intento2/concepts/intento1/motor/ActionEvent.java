package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor;

// Evento completo que ocurrió en el sistema (para el historial/traza)
public record ActionEvent(ActionInput input, ActionOutput output) {
}

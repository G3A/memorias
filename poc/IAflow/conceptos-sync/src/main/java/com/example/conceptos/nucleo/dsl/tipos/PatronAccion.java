package com.example.conceptos.nucleo.dsl.tipos;

import java.util.Map;

public record PatronAccion(
    String concepto,
    String accion,
    Map<String, Object> entradaFija,
    Map<String, String> bindingsEntrada,
    Map<String, Object> salidaFija,
    Map<String, String> bindingsSalida,
    Boolean requiereExito
) {}
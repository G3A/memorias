package com.example.conceptos.nucleo.dsl.tipos;

import java.util.Map;

public record Invocacion(
    String concepto,
    String accion,
    Map<String, ValorArgumento> argumentos,
    Condicion condicion
) {}
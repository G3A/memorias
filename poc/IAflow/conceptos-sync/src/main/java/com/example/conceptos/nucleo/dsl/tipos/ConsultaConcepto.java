package com.example.conceptos.nucleo.dsl.tipos;

import java.util.Map;

public record ConsultaConcepto(
    String concepto,
    String sujeto,
    Map<String, String> propiedadesVariable,
    Map<String, Object> propiedadesFijas,
    boolean esOpcional
) {}
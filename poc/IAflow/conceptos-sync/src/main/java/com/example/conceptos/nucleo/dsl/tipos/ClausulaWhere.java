package com.example.conceptos.nucleo.dsl.tipos;

import java.util.List;

public record ClausulaWhere(
    List<ConsultaConcepto> consultas,
    List<ConsultaConcepto> opcionales,
    List<Filtro> filtros,
    List<BindExpresion> binds,
    String agruparPor
) {
    public static ClausulaWhere vacia() {
        return new ClausulaWhere(List.of(), List.of(), List.of(), List.of(), null);
    }
}
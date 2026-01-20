package com.example.conceptos.nucleo.dsl.tipos;

import java.util.List;

public sealed interface Filtro {
    record Simple(String variable, Operador operador, Object valor) implements Filtro {}
    record Compuesto(Filtro izquierda, Conector conector, Filtro derecha) implements Filtro {}
    record NotExists(ClausulaWhere subConsulta) implements Filtro {}
    record Union(List<ClausulaWhere> alternativas) implements Filtro {}
}
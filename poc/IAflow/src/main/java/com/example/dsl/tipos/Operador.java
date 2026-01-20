package com.example.dsl.tipos;

/**
 * Enum para operadores en expresiones SPARQL.
 */
public enum Operador {
    IGUAL("="),
    DIFERENTE("!="),
    MAYOR(">"),
    MENOR("<"),
    MAYOR_IGUAL(">="),
    MENOR_IGUAL("<=");

    private final String simbolo;

    Operador(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }
}
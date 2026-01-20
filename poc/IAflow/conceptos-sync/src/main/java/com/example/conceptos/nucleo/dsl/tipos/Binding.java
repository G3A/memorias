package com.example.conceptos.nucleo.dsl.tipos;

public record Binding(String variable) {
    public static Binding de(String variable) {
        return new Binding(variable);
    }
}
package com.example.conceptos.nucleo.dsl.tipos;

import java.util.Map;

public sealed interface ValorArgumento {
    record DeBinding(Binding binding) implements ValorArgumento {}
    record Literal(Object valor) implements ValorArgumento {}
    record Objeto(Map<String, ValorArgumento> campos) implements ValorArgumento {}
    record Lista(Binding binding) implements ValorArgumento {}
}
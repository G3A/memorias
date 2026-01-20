package com.example.conceptos.nucleo.dsl.tipos;

import java.util.List;
import java.util.Map;

public sealed interface Argumento {
    record Variable(String nombre) implements Argumento {}
    record Literal(Object valor) implements Argumento {}
}
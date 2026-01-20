package com.example.conceptos.nucleo.dsl.tipos;

import java.util.List;

public record BindExpresion(Funcion funcion, List<Argumento> argumentos, String comoVariable) {}
package com.example.conceptos.nucleo.dsl;

import java.util.UUID;
import com.example.conceptos.nucleo.dsl.tipos.*;

record SincronizacionImpl(
    UUID id,
    String nombre,
    ClausulaWhen when,
    ClausulaWhere where,
    ClausulaThen then
) implements Sincronizacion {}
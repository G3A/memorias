package com.example.conceptos.nucleo.dsl;

import java.util.UUID;

import com.example.conceptos.nucleo.dsl.tipos.*;

public interface Sincronizacion {
    UUID id();
    String nombre();
    ClausulaWhen when();
    ClausulaWhere where();
    ClausulaThen then();
    
    static SincronizacionBuilder builder() {
        return new SincronizacionBuilder();
    }
}
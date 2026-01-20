package com.example.conceptos.nucleo.dsl;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

import com.example.conceptos.nucleo.dsl.tipos.ClausulaThen;
import com.example.conceptos.nucleo.dsl.tipos.ClausulaWhen;
import com.example.conceptos.nucleo.dsl.tipos.ClausulaWhere;

public class SincronizacionBuilder {
    private UUID id;
    private String nombre;
    private ClausulaWhen when;
    private ClausulaWhere where = ClausulaWhere.vacia();
    private ClausulaThen then;
    
    public SincronizacionBuilder id(UUID id) {
        this.id = id;
        return this;
    }
    
    public SincronizacionBuilder nombre(String nombre) {
        this.nombre = nombre;
        return this;
    }
    
    public SincronizacionBuilder when(Function<WhenBuilder, WhenBuilder> fn) {
        this.when = fn.apply(new WhenBuilder()).build();
        return this;
    }
    
    public SincronizacionBuilder where(Function<WhereBuilder, WhereBuilder> fn) {
        this.where = fn.apply(new WhereBuilder()).build();
        return this;
    }
    
    public SincronizacionBuilder then(Function<ThenBuilder, ThenBuilder> fn) {
        this.then = fn.apply(new ThenBuilder()).build();
        return this;
    }
    
    public Sincronizacion build() {
        Objects.requireNonNull(nombre, "nombre es requerido");
        Objects.requireNonNull(when, "cláusula when es requerida");
        Objects.requireNonNull(then, "cláusula then es requerida");
        
        if (id == null) id = UUID.randomUUID();
        
        return new SincronizacionImpl(id, nombre, when, where, then);
    }
}
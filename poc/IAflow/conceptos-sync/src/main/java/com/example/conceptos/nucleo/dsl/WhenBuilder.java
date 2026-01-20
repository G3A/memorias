package com.example.conceptos.nucleo.dsl;

import java.util.*;
import com.example.conceptos.nucleo.dsl.tipos.*;

public class WhenBuilder {
    private final List<PatronAccion> patrones = new ArrayList<>();
    private PatronBuilder patronActual;
    
    public PatronBuilder patron(String concepto, String accion) {
        if (patronActual != null) {
            patrones.add(patronActual.build());
        }
        patronActual = new PatronBuilder(this, concepto, accion);
        return patronActual;
    }
    
    public WhenBuilder y() {
        if (patronActual != null) {
            patrones.add(patronActual.build());
            patronActual = null;
        }
        return this;
    }
    
    ClausulaWhen build() {
        if (patronActual != null) {
            patrones.add(patronActual.build());
        }
        return new ClausulaWhen(List.copyOf(patrones));
    }
    
    // Builder interno para patrón
    public static class PatronBuilder {
        private final WhenBuilder parent;
        private final String concepto;
        private final String accion;
        private final Map<String, Object> entradaFija = new HashMap<>();
        private final Map<String, String> bindingsEntrada = new HashMap<>();
        private final Map<String, Object> salidaFija = new HashMap<>();
        private final Map<String, String> bindingsSalida = new HashMap<>();
        private Boolean requiereExito = null; // null = cualquiera
        
        PatronBuilder(WhenBuilder parent, String concepto, String accion) {
            this.parent = parent;
            this.concepto = concepto;
            this.accion = accion;
        }
        
        public PatronBuilder entradaFija(String campo, Object valor) {
            this.entradaFija.put(campo, valor);
            return this;
        }
        
        public PatronBuilder bindEntrada(String campo, String variable) {
            this.bindingsEntrada.put(campo, variable);
            return this;
        }
        
        public PatronBuilder salidaFija(String campo, Object valor) {
            this.salidaFija.put(campo, valor);
            return this;
        }
        
        public PatronBuilder bindSalida(String campo, String variable) {
            this.bindingsSalida.put(campo, variable);
            return this;
        }
        
        public PatronBuilder requiereExito() {
            this.requiereExito = true;
            return this;
        }
        
        public PatronBuilder requiereError() {
            this.requiereExito = false;
            return this;
        }
        
        public PatronBuilder cualquierResultado() {
            this.requiereExito = null;
            return this;
        }
        
        public WhenBuilder y() {
            return parent.y();
        }
        
        PatronAccion build() {
            return new PatronAccion(
                concepto, accion,
                Map.copyOf(entradaFija),
                Map.copyOf(bindingsEntrada),
                Map.copyOf(salidaFija),
                Map.copyOf(bindingsSalida),
                requiereExito
            );
        }
    }
}
package com.example.conceptos.nucleo.dsl;

import java.util.*;
import java.util.function.Function;
import com.example.conceptos.nucleo.dsl.tipos.*;

public class ThenBuilder {
    private final List<Invocacion> invocaciones = new ArrayList<>();
    private InvocacionBuilder invocacionActual;
    
    public InvocacionBuilder invocar(String concepto, String accion) {
        if (invocacionActual != null) {
            invocaciones.add(invocacionActual.build());
        }
        invocacionActual = new InvocacionBuilder(this, concepto, accion);
        return invocacionActual;
    }
    
    public ThenBuilder e() {
        if (invocacionActual != null) {
            invocaciones.add(invocacionActual.build());
            invocacionActual = null;
        }
        return this;
    }
    
    // Invocación condicional
    public CondicionBuilder siVariable(String variable) {
        return new CondicionBuilder(this, variable);
    }
    
    ClausulaThen build() {
        if (invocacionActual != null) {
            invocaciones.add(invocacionActual.build());
        }
        return new ClausulaThen(List.copyOf(invocaciones));
    }
    
    // ========== Builder interno: Invocación ==========
    
    public static class InvocacionBuilder {
        private final ThenBuilder parent;
        private final String concepto;
        private final String accion;
        private final Map<String, ValorArgumento> argumentos = new LinkedHashMap<>();
        
        InvocacionBuilder(ThenBuilder parent, String concepto, String accion) {
            this.parent = parent;
            this.concepto = concepto;
            this.accion = accion;
        }
        
        public InvocacionBuilder argumento(String nombre, Binding binding) {
            this.argumentos.put(nombre, new ValorArgumento.DeBinding(binding));
            return this;
        }
        
        public InvocacionBuilder argumentoFijo(String nombre, Object valor) {
            this.argumentos.put(nombre, new ValorArgumento.Literal(valor));
            return this;
        }
        
        public InvocacionBuilder argumentoObjeto(String nombre, Function<ObjetoBuilder, ObjetoBuilder> fn) {
            ObjetoBuilder ob = fn.apply(new ObjetoBuilder());
            this.argumentos.put(nombre, new ValorArgumento.Objeto(ob.build()));
            return this;
        }
        
        public ThenBuilder e() {
            return parent.e();
        }
        
        Invocacion build() {
            return new Invocacion(concepto, accion, Map.copyOf(argumentos), null);
        }
    }
    
    // ========== Builder interno: Objeto anidado ==========
    
    public static class ObjetoBuilder {
        private final Map<String, ValorArgumento> campos = new LinkedHashMap<>();
        
        public ObjetoBuilder campo(String nombre, Binding binding) {
            this.campos.put(nombre, new ValorArgumento.DeBinding(binding));
            return this;
        }
        
        public ObjetoBuilder campoFijo(String nombre, Object valor) {
            this.campos.put(nombre, new ValorArgumento.Literal(valor));
            return this;
        }
        
        public ObjetoBuilder objeto(String nombre, Function<ObjetoBuilder, ObjetoBuilder> fn) {
            ObjetoBuilder inner = fn.apply(new ObjetoBuilder());
            this.campos.put(nombre, new ValorArgumento.Objeto(inner.build()));
            return this;
        }
        
        Map<String, ValorArgumento> build() {
            return Map.copyOf(campos);
        }
    }
    
    // ========== Builder interno: Condición ==========
    
    public static class CondicionBuilder {
        private final ThenBuilder parent;
        private final String variable;
        
        CondicionBuilder(ThenBuilder parent, String variable) {
            this.parent = parent;
            this.variable = variable;
        }
        
        public InvocacionBuilder esTrue() {
            InvocacionBuilder ib = parent.invocacionActual;
            if (ib != null) {
                // Need to modify InvocacionBuilder to support condition
                // For now, just return it
            }
            return ib;
        }
        
        public InvocacionBuilder esFalse() {
            InvocacionBuilder ib = parent.invocacionActual;
            if (ib != null) {
                // Set condition
            }
            return ib;
        }
        
        public InvocacionBuilder esIgualA(Object valor) {
            InvocacionBuilder ib = parent.invocacionActual;
            if (ib != null) {
                // Set condition
            }
            return ib;
        }
    }
}
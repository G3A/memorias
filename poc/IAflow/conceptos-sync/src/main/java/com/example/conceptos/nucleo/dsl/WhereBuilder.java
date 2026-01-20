package com.example.conceptos.nucleo.dsl;

import java.util.*;
import java.util.function.Function;
import com.example.conceptos.nucleo.dsl.tipos.*;

public class WhereBuilder {
    private final List<ConsultaConcepto> consultas = new ArrayList<>();
    private final List<ConsultaConcepto> opcionales = new ArrayList<>();
    private final List<Filtro> filtros = new ArrayList<>();
    private final List<BindExpresion> binds = new ArrayList<>();
    private String agruparPor = null;
    
    // ========== Consultas a Conceptos ==========
    
    public ConsultaBuilder consultarConcepto(String concepto) {
        return new ConsultaBuilder(this, concepto, false);
    }
    
    public WhereBuilder y() {
        return this;
    }
    
    // ========== OPTIONAL ==========
    
    public WhereBuilder opcional(Function<WhereBuilder, WhereBuilder> fn) {
        WhereBuilder inner = fn.apply(new WhereBuilder());
        this.consultas.addAll(inner.consultas.stream()
            .map(c -> new ConsultaConcepto(c.concepto(), c.sujeto(),
                c.propiedadesVariable(), c.propiedadesFijas(), true))
            .toList());
        return this;
    }
    
    // ========== FILTER ==========
    
    public WhereBuilder filtro(Function<FiltroBuilder, FiltroBuilder> fn) {
        FiltroBuilder fb = fn.apply(new FiltroBuilder());
        this.filtros.add(fb.build());
        return this;
    }
    
    // ========== BIND ==========
    
    public WhereBuilder bind(Funcion funcion, String comoVariable) {
        this.binds.add(new BindExpresion(funcion, List.of(), comoVariable));
        return this;
    }
    
    public WhereBuilder bind(Function<BindBuilder, BindBuilder> fn) {
        BindBuilder bb = fn.apply(new BindBuilder());
        this.binds.add(bb.build());
        return this;
    }
    
    // ========== COALESCE ==========
    
    public WhereBuilder coalesce(String variable, Object valorDefecto, String comoVariable) {
        this.binds.add(new BindExpresion(
            Funcion.COALESCE, 
            List.of(new Argumento.Variable(variable), new Argumento.Literal(valorDefecto)),
            comoVariable
        ));
        return this;
    }
    
    // ========== NOT EXISTS ==========
    
    public WhereBuilder noExiste(Function<WhereBuilder, WhereBuilder> fn) {
        WhereBuilder inner = fn.apply(new WhereBuilder());
        this.filtros.add(new Filtro.NotExists(inner.build()));
        return this;
    }
    
    // ========== UNION ==========
    
    public UnionBuilder union() {
        return new UnionBuilder(this);
    }
    
    // ========== Agregaciones ==========
    
    public WhereBuilder contar(String variable, String comoVariable) {
        this.binds.add(new BindExpresion(
            Funcion.COUNT,
            List.of(new Argumento.Variable(variable)),
            comoVariable
        ));
        return this;
    }
    
    public WhereBuilder agruparPor(String variable) {
        this.agruparPor = variable;
        return this;
    }
    
    // ========== Build ==========
    
    ClausulaWhere build() {
        return new ClausulaWhere(
            List.copyOf(consultas),
            List.copyOf(opcionales),
            List.copyOf(filtros),
            List.copyOf(binds),
            agruparPor
        );
    }
    
    void agregarConsulta(ConsultaConcepto consulta) {
        this.consultas.add(consulta);
    }
    
    // ========== Builder interno: Consulta ==========
    
    public static class ConsultaBuilder {
        private final WhereBuilder parent;
        private final String concepto;
        private final boolean esOpcional;
        private String sujeto;
        private final Map<String, String> propiedadesVariable = new HashMap<>();
        private final Map<String, Object> propiedadesFijas = new HashMap<>();
        
        ConsultaBuilder(WhereBuilder parent, String concepto, boolean esOpcional) {
            this.parent = parent;
            this.concepto = concepto;
            this.esOpcional = esOpcional;
        }
        
        public ConsultaBuilder sujeto(String variable) {
            this.sujeto = variable;
            return this;
        }
        
        public ConsultaBuilder propiedad(String propiedad, String variable) {
            this.propiedadesVariable.put(propiedad, variable);
            return this;
        }
        
        public ConsultaBuilder propiedadFija(String propiedad, Object valor) {
            this.propiedadesFijas.put(propiedad, valor);
            return this;
        }
        
        // Alias corto
        public ConsultaBuilder prop(String propiedad, String variable) {
            return propiedad(propiedad, variable);
        }
        
        public WhereBuilder y() {
            parent.agregarConsulta(build());
            return parent;
        }
        
        ConsultaConcepto build() {
            return new ConsultaConcepto(
                concepto, sujeto,
                Map.copyOf(propiedadesVariable),
                Map.copyOf(propiedadesFijas),
                esOpcional
            );
        }
    }
    
    // ========== Builder interno: Filtro ==========
    
    public static class FiltroBuilder {
        private String variable;
        private Operador operador;
        private Object valor;
        private FiltroBuilder siguiente;
        private Conector conector;
        
        public FiltroBuilder variable(String variable) {
            this.variable = variable;
            return this;
        }
        
        public FiltroBuilder igualA(Object valor) {
            this.operador = Operador.IGUAL;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder noIgualA(Object valor) {
            this.operador = Operador.NO_IGUAL;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder mayorQue(Object valor) {
            this.operador = Operador.MAYOR;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder menorQue(Object valor) {
            this.operador = Operador.MENOR;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder mayorOIgualQue(Object valor) {
            this.operador = Operador.MAYOR_IGUAL;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder menorOIgualQue(Object valor) {
            this.operador = Operador.MENOR_IGUAL;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder funcion(String funcion, String variable, Object argumento) {
            this.operador = Operador.FUNCION;
            this.valor = new FuncionFiltro(funcion, variable, argumento);
            return this;
        }
        
        public FiltroBuilder y() {
            this.conector = Conector.AND;
            this.siguiente = new FiltroBuilder();
            return siguiente;
        }
        
        public FiltroBuilder o() {
            this.conector = Conector.OR;
            this.siguiente = new FiltroBuilder();
            return siguiente;
        }
        
        Filtro build() {
            Filtro.Simple simple = new Filtro.Simple(variable, operador, valor);
            if (siguiente != null && conector != null) {
                return new Filtro.Compuesto(simple, conector, siguiente.build());
            }
            return simple;
        }
    }
    
    // ========== Builder interno: Bind ==========
    
    public static class BindBuilder {
        private Funcion funcion;
        private final List<Argumento> argumentos = new ArrayList<>();
        private String comoVariable;
        
        public BindBuilder funcion(String nombre) {
            this.funcion = Funcion.valueOf(nombre.toUpperCase());
            return this;
        }
        
        public BindBuilder funcion(Funcion funcion) {
            this.funcion = funcion;
            return this;
        }
        
        public BindBuilder argumento(Object literal) {
            this.argumentos.add(new Argumento.Literal(literal));
            return this;
        }
        
        public BindBuilder variable(String variable) {
            this.argumentos.add(new Argumento.Variable(variable));
            return this;
        }
        
        public BindBuilder como(String variable) {
            this.comoVariable = variable;
            return this;
        }
        
        BindExpresion build() {
            return new BindExpresion(funcion, List.copyOf(argumentos), comoVariable);
        }
    }
    
    // ========== Builder interno: Union ==========
    
    public static class UnionBuilder {
        private final WhereBuilder parent;
        private final List<ClausulaWhere> alternativas = new ArrayList<>();
        
        UnionBuilder(WhereBuilder parent) {
            this.parent = parent;
        }
        
        public UnionBuilder alternativa(Function<WhereBuilder, WhereBuilder> fn) {
            WhereBuilder inner = fn.apply(new WhereBuilder());
            alternativas.add(inner.build());
            return this;
        }
        
        public WhereBuilder fin() {
            // Agregar la unión como un tipo especial
            parent.filtros.add(new Filtro.Union(List.copyOf(alternativas)));
            return parent;
        }
    }
}
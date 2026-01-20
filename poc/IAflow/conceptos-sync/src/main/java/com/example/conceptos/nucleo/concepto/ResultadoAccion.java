package com.example.conceptos.nucleo.concepto;

import java.util.*;

/**
 * Resultado de una acción: éxito con valor O error.
 * Nunca ambos. Inmutable.
 *
 * 🏗️ ARQUITECTO: Provee este tipo sellado.
 */
public sealed interface ResultadoAccion<T> {

    final class Exito<T> implements ResultadoAccion<T> {
        private final T valor;
        private final Map<String, Object> metadata;

        public Exito(T valor, Map<String, Object> metadata) {
            this.valor = valor;
            this.metadata = Map.copyOf(metadata);
        }

        public Exito(T valor) {
            this(valor, Map.of());
        }

        public T getValor() { return valor; }
        public Map<String, Object> metadata() { return metadata; }
    }

    final class Error<T> implements ResultadoAccion<T> {
        private final String codigo;
        private final String mensaje;
        private final Map<String, Object> detalles;

        public Error(String codigo, String mensaje, Map<String, Object> detalles) {
            this.codigo = codigo;
            this.mensaje = mensaje;
            this.detalles = Map.copyOf(detalles);
        }

        public Error(String codigo, String mensaje) {
            this(codigo, mensaje, Map.of());
        }

        public String codigo() { return codigo; }
        public String mensaje() { return mensaje; }
        public Map<String, Object> detalles() { return detalles; }
    }

    // Métodos de fábrica
    static <T> ResultadoAccion<T> exito(T valor) {
        return new Exito<>(valor);
    }

    static <T> ResultadoAccion<T> exito(T valor, Map<String, Object> metadata) {
        return new Exito<>(valor, metadata);
    }

    static <T> ResultadoAccion<T> error(String codigo, String mensaje) {
        return new Error<>(codigo, mensaje);
    }

    // Utilidades
    default boolean esExito() {
        return this instanceof Exito;
    }

    default boolean esError() {
        return this instanceof Error;
    }

    default Optional<T> valor() {
        if (this instanceof Exito) {
            return Optional.of(((Exito<T>) this).getValor());
        }
        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    default <U> ResultadoAccion<U> map(java.util.function.Function<T, U> fn) {
        if (this instanceof Exito) {
            Exito<T> e = (Exito<T>) this;
            return new Exito<>(fn.apply(e.getValor()), e.metadata());
        } else {
            Error<T> e = (Error<T>) this;
            return new Error<>(e.codigo(), e.mensaje(), e.detalles());
        }
    }

    @SuppressWarnings("unchecked")
    default <U> ResultadoAccion<U> flatMap(java.util.function.Function<T, ResultadoAccion<U>> fn) {
        if (this instanceof Exito) {
            Exito<T> e = (Exito<T>) this;
            return fn.apply(e.getValor());
        } else {
            Error<T> e = (Error<T>) this;
            return new Error<>(e.codigo(), e.mensaje(), e.detalles());
        }
    }
}
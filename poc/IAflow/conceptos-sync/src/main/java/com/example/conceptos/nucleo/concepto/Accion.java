package com.example.conceptos.nucleo.concepto;

import java.lang.annotation.*;

/**
 * Marca un método como una Acción de concepto.
 * Las acciones son funciones puras: entrada -> salida.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Accion {
    String nombre();
    String descripcion() default "";
}
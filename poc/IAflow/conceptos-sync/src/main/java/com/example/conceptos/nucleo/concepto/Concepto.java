package com.example.conceptos.nucleo.concepto;

import java.lang.annotation.*;

/**
 * Marca una clase como un Concepto.
 *
 * 🏗️ ARQUITECTO: Define esta anotación.
 * 🤖 IA: La usa al generar conceptos desde especificaciones.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Concepto {
    String nombre();
    String proposito();
    String version() default "1.0";
}
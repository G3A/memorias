package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor;

import java.util.*;

// 1. La Acción: Representa tanto la entrada (input) como la salida (output)
// Es inmutable y puramente datos.
public record ActionInput(String concept, String actionName, Map<String, Object> args) {}


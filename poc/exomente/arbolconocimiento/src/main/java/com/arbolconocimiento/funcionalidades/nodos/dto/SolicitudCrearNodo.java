package com.arbolconocimiento.funcionalidades.nodos.dto;


import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record SolicitudCrearNodo(
        @NotBlank String contenido,
        UUID padreId
) {}
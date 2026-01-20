package com.example.conceptos.conceptos.usuario;

import java.util.UUID;

public record Usuario(UUID id, String nombre, String email) {}
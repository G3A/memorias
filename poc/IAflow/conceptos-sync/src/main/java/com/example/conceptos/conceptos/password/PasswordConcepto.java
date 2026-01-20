package com.example.conceptos.conceptos.password;

import com.example.conceptos.nucleo.concepto.*;

/**
 * concept Password [P, U]
 * purpose: autenticar usuarios mediante contraseña
 *
 * state:
 *   passwords: set P
 *   user: P -> U
 *   hash: P -> string
 *
 * 🤖 IA: Generó esta especificación desde el prompt:
 *        "Create a Password concept for user authentication"
 *
 * 👨‍💻 DEV: Removió reset/completeReset para manejar con JWT
 */
@Concepto(
    nombre = "Password",
    proposito = "autenticar usuarios mediante contraseña",
    version = "1.0"
)
public class PasswordConcepto {
    // Marker class - la lógica está en PasswordAcciones
}
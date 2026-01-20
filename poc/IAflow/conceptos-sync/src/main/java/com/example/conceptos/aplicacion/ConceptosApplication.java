package com.example.conceptos.aplicacion;

import com.example.conceptos.conceptos.password.PasswordAcciones;
import com.example.conceptos.conceptos.perfil.PerfilAcciones;
import com.example.conceptos.conceptos.usuario.UsuarioAcciones;
import com.example.conceptos.conceptos.usuario.UsuarioRepositorio;
import com.example.conceptos.nucleo.sincronizacion.MotorSincronizacion;
import com.example.conceptos.sincronizaciones.RegistroSincronizaciones;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.example.conceptos")
@EnableJpaRepositories(basePackages = "com.example.conceptos")
@EntityScan(basePackages = "com.example.conceptos")
public class ConceptosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConceptosApplication.class, args);
    }

    @Bean
    public Runnable registerActions(MotorSincronizacion motor,
                                   PasswordAcciones passwordAcciones,
                                   UsuarioAcciones usuarioAcciones,
                                   PerfilAcciones perfilAcciones) {
        return () -> {
            // Registrar ejecutores de acciones
            motor.registrarEjecutor("Password", "validar", passwordAcciones::validar);
            motor.registrarEjecutor("Password", "establecer", passwordAcciones::establecer);
            motor.registrarEjecutor("Usuario", "registrar", entrada -> {
                // Inyectar repositorio para validaciones
                return usuarioAcciones.registrar(entrada);
            });
            motor.registrarEjecutor("Perfil", "crear", perfilAcciones::crear);
            motor.registrarEjecutor("Web", "responder", args ->
                com.example.conceptos.nucleo.concepto.ResultadoAccion.exito(args));

            // Registrar sincronizaciones
            new RegistroSincronizaciones(motor);
        };
    }
}
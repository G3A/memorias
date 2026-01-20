package com.example.workflow;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeDatabase(RequestRepository repository) {
        return args -> {
            repository.save(new Request("Solicitud de vacaciones de Juan", "Vacation", "Pending"));
            repository.save(new Request("Permiso por enfermedad de María", "Sick Leave", "Approved"));
            repository.save(new Request("Solicitud de teletrabajo de Pedro", "Work from Home", "Pending"));
            repository.save(new Request("Aprobación de presupuesto de Ana", "Budget Approval", "Rejected"));
            repository.save(new Request("Solicitud de capacitación de Carlos", "Training", "Pending"));

            System.out.println("Datos de prueba inicializados en la base de datos.");
        };
    }
}
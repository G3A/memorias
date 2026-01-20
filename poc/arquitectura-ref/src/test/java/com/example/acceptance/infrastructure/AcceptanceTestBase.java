package com.example.acceptance.infrastructure;

import com.example.acceptance.drivers.database.DatabaseDriver;
import com.example.acceptance.drivers.email.EmailDriver;
import com.example.acceptance.drivers.http.RestApiDriver;
import com.example.acceptance.dsl.ApplicationDsl;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Clase base para todos los tests de aceptación.
 *
 * Configura:
 * - Spring Boot en modo test con servidor real
 * - PostgreSQL real via TestContainers
 * - Mailhog para captura de emails
 * - Drivers y DSL listos para usar
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Import(TestContainersConfig.class)
public abstract class AcceptanceTestBase {

    @Container
    protected static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @Container
    protected static final MailhogContainer mailhog = new MailhogContainer();

    @LocalServerPort
    protected int port;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    // Drivers (Layer 3)
    protected RestApiDriver restApiDriver;
    protected DatabaseDriver databaseDriver;
    protected EmailDriver emailDriver;

    // DSL (Layer 2)
    protected ApplicationDsl app;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Database
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");

        // Email (Mailhog)
        registry.add("spring.mail.host", mailhog::getSmtpHost);
        registry.add("spring.mail.port", mailhog::getSmtpPort);
    }

    @BeforeEach
    void setUpBase() {
        // Configurar RestAssured
        RestAssured.port = port;
        RestAssured.basePath = "/api";

        // Inicializar drivers
        restApiDriver = new RestApiDriver(port);
        databaseDriver = new DatabaseDriver(jdbcTemplate);
        emailDriver = new EmailDriver(mailhog.getHttpEndpoint());

        // Inicializar DSL
        app = new ApplicationDsl(restApiDriver, databaseDriver, emailDriver);

        // Limpiar estado entre tests
        cleanupState();
    }

    private void cleanupState() {
        databaseDriver.clearAllTables();
        emailDriver.clearAllEmails();
    }
}
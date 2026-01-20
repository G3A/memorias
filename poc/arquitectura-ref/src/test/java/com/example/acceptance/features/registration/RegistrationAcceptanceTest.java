package com.example.acceptance.features.registration;

import com.example.acceptance.dsl.users.RegistrationResult;
import com.example.acceptance.dsl.users.UserBuilder;
import com.example.acceptance.infrastructure.AcceptanceTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static com.example.acceptance.dsl.users.UserBuilder.aUser;
import static com.example.acceptance.dsl.users.UserBuilder.aUserWithWeakPassword;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * ACCEPTANCE TESTS - Feature: Registro de Usuario
 * 
 * Estos tests verifican el comportamiento del sistema desde la perspectiva
 * del usuario, usando infraestructura REAL (PostgreSQL, SMTP).
 * 
 * Cada test corresponde a un criterio de aceptación de la historia de usuario.
 */
@DisplayName("Feature: Registro de Usuario")
class RegistrationAcceptanceTest extends AcceptanceTestBase {
    
    @Nested
    @DisplayName("AC-1: Registro exitoso con datos válidos")
    class RegistroExitoso {
        
        @Test
        @DisplayName("""
            DADO que soy un visitante nuevo
            CUANDO me registro con username, email y password válidos
            ENTONCES mi cuenta es creada exitosamente
            Y mi contraseña es almacenada de forma segura
            Y recibo un email de bienvenida
            """)
        void registroCompletoExitoso() {
            // GIVEN - Datos de usuario válidos
            UserBuilder newUser = aUser()
                .withUsername("john_doe")
                .withEmail("john@example.com")
                .withPassword("SecurePass123");
            
            // WHEN - Me registro
            RegistrationResult result = app.users()
                .registerAndWaitForWelcomeEmail(newUser);
            
            // THEN - Verificaciones encadenadas con DSL
            app.users().assertThat(result)
                .wasSuccessful()
                .hasStatusCode(201)
                .userExistsInDatabase()
                .passwordWasSet()
                .welcomeEmailWasSent();
        }
        
        @Test
        @DisplayName("el usuario puede registrarse con email en formato válido")
        void registroConDiferentesEmailsValidos() {
            String[] validEmails = {
                "user@example.com",
                "user.name@example.com",
                "user+tag@example.co.uk"
            };
            
            for (int i = 0; i < validEmails.length; i++) {
                RegistrationResult result = app.users().register(
                    aUser()
                        .withUsername("user" + i)
                        .withEmail(validEmails[i])
                );
                
                app.users().assertThat(result)
                    .wasSuccessful()
                    .userExistsInDatabase();
            }
        }
    }
    
    @Nested
    @DisplayName("AC-2: Password debe cumplir requisitos de seguridad")
    class PasswordSeguro {
        
        @Test
        @DisplayName("""
            DADO que intento registrarme con password menor a 8 caracteres
            CUANDO el sistema procesa mi registro
            ENTONCES el registro es rechazado
            Y recibo un mensaje indicando los requisitos
            """)
        void passwordDemasiadoCorto() {
            // GIVEN
            UserBuilder userWithWeakPassword = aUser()
                .withPassword("Short1");
            
            // WHEN
            RegistrationResult result = app.users().register(userWithWeakPassword);
            
            // THEN
            app.users().assertThat(result)
                .failed()
                .hasStatusCode(400)
                .failedWithMessage("8 characters")
                .userDoesNotExistInDatabase();
        }
        
        @Test
        @DisplayName("password sin mayúsculas es rechazado")
        void passwordSinMayusculas() {
            RegistrationResult result = app.users().register(
                aUser().withPassword("lowercase123")
            );
            
            app.users().assertThat(result)
                .failed()
                .failedWithMessage("uppercase");
        }
        
        @Test
        @DisplayName("password sin números es rechazado")
        void passwordSinNumeros() {
            RegistrationResult result = app.users().register(
                aUser().withPassword("NoNumbersHere")
            );
            
            app.users().assertThat(result)
                .failed()
                .failedWithMessage("digit");
        }
    }
    
    @Nested
    @DisplayName("AC-3: Username debe ser único")
    class UsernameUnico {
        
        @Test
        @DisplayName("""
            DADO que ya existe un usuario con username "john_doe"
            CUANDO intento registrarme con el mismo username
            ENTONCES el registro falla
            Y recibo un mensaje de error apropiado
            """)
        void usernameDuplicado() {
            // GIVEN - Usuario existente
            app.users().register(
                aUser()
                    .withUsername("john_doe")
                    .withEmail("john@example.com")
            );
            
            // WHEN - Intento registrar con mismo username
            RegistrationResult result = app.users().register(
                aUser()
                    .withUsername("john_doe")
                    .withEmail("different@example.com")
            );
            
            // THEN
            app.users().assertThat(result)
                .failed()
                .hasStatusCode(409)
                .failedWithMessage("Username already exists");
            
            // Solo debe existir un usuario con ese username
            assertThat(app.users().count()).isEqualTo(1);
        }
    }
    
    @Nested
    @DisplayName("AC-4: Email debe ser único")
    class EmailUnico {
        
        @Test
        @DisplayName("""
            DADO que ya existe un usuario con email "john@example.com"
            CUANDO intento registrarme con el mismo email
            ENTONCES el registro falla
            """)
        void emailDuplicado() {
            // GIVEN
            app.users().register(
                aUser()
                    .withUsername("first_user")
                    .withEmail("shared@example.com")
            );
            
            // WHEN
            RegistrationResult result = app.users().register(
                aUser()
                    .withUsername("second_user")
                    .withEmail("shared@example.com")
            );
            
            // THEN
            app.users().assertThat(result)
                .failed()
                .failedWithMessage("Email already exists");
        }
    }
    
    @Nested
    @DisplayName("Escenarios de email de bienvenida")
    class EmailBienvenida {
        
        @Test
        @DisplayName("el email de bienvenida contiene el username")
        void emailContieneUsername() {
            String username = "welcome_test_user";
            
            RegistrationResult result = app.users().registerAndWaitForWelcomeEmail(
                aUser()
                    .withUsername(username)
                    .withEmail("welcome@example.com")
            );
            
            app.users().assertThat(result)
                .wasSuccessful()
                .emailWasSentWithSubject("Welcome");
            
            // Verificar contenido del email
            app.emails().findEmailTo("welcome@example.com")
                .ifPresent(email -> 
                    assertThat(email.body()).contains(username)
                );
        }
    }
    
    @Nested
    @DisplayName("Escenarios de concurrencia")
    class Concurrencia {
        
        @Test
        @DisplayName("registros simultáneos con mismo email: solo uno tiene éxito")
        void registrosSimultaneosMismoEmail() throws InterruptedException {
            String sharedEmail = "concurrent@example.com";
            
            // Crear dos threads que intentan registrar simultáneamente
            Thread thread1 = new Thread(() -> 
                app.users().register(
                    aUser()
                        .withUsername("user1")
                        .withEmail(sharedEmail)
                )
            );
            
            Thread thread2 = new Thread(() -> 
                app.users().register(
                    aUser()
                        .withUsername("user2")
                        .withEmail(sharedEmail)
                )
            );
            
            thread1.start();
            thread2.start();
            thread1.join();
            thread2.join();
            
            // Solo un usuario debe existir con ese email
            assertThat(app.users().existsWithEmail(sharedEmail)).isTrue();
            assertThat(app.users().count()).isEqualTo(1);
        }
    }
}
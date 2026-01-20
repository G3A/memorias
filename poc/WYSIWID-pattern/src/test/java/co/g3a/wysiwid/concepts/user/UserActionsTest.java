package co.g3a.wysiwid.concepts.user;

import co.g3a.wysiwid.concepts.ActionResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests PUROS para UserActions.
 * 
 * - Sin mocks
 * - Sin I/O
 * - Sin Spring
 * - Sin base de datos
 * - Instantáneos
 * - Determinísticos
 * 
 * Solo probamos: f(state, input) → result
 */
@DisplayName("UserActions")
class UserActionsTest {
    
    @Nested
    @DisplayName("register")
    class Register {
        
        @Test
        @DisplayName("debe registrar usuario con datos válidos")
        void shouldRegisterWithValidData() {
            // Given: estado vacío
            UserState state = UserState.empty();
            UUID userId = UUID.randomUUID();
            
            // When: ejecutamos la acción
            ActionResult<UserState> result = UserActions.register(
                state, userId, "john_doe", "john@example.com"
            );
            
            // Then: éxito con nuevo estado
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getNewState()).hasValueSatisfying(newState -> {
                assertThat(newState.hasUser(userId)).isTrue();
                assertThat(newState.getName(userId)).hasValue("john_doe");
                assertThat(newState.getEmail(userId)).hasValue("john@example.com");
                assertThat(newState.count()).isEqualTo(1);
            });
        }
        
        @Test
        @DisplayName("debe fallar con nombre vacío")
        void shouldFailWithEmptyName() {
            UserState state = UserState.empty();
            
            ActionResult<UserState> result = UserActions.register(
                state, UUID.randomUUID(), "", "john@example.com"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError()).hasValue("Name is required");
        }
        
        @Test
        @DisplayName("debe fallar con nombre muy corto")
        void shouldFailWithShortName() {
            UserState state = UserState.empty();
            
            ActionResult<UserState> result = UserActions.register(
                state, UUID.randomUUID(), "ab", "john@example.com"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("3 characters"));
        }
        
        @Test
        @DisplayName("debe fallar con email inválido")
        void shouldFailWithInvalidEmail() {
            UserState state = UserState.empty();
            
            ActionResult<UserState> result = UserActions.register(
                state, UUID.randomUUID(), "john_doe", "invalid"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError()).hasValue("Valid email is required");
        }
        
        @Test
        @DisplayName("debe fallar con username duplicado")
        void shouldFailWithDuplicateUsername() {
            // Given: estado con usuario existente
            UserState state = UserState.empty()
                .withUser(UUID.randomUUID(), "john_doe", "john@example.com");
            
            // When: intentamos registrar con mismo username
            ActionResult<UserState> result = UserActions.register(
                state, UUID.randomUUID(), "john_doe", "other@example.com"
            );
            
            // Then: falla
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError()).hasValue("Username already exists");
        }
        
        @Test
        @DisplayName("debe fallar con email duplicado")
        void shouldFailWithDuplicateEmail() {
            UserState state = UserState.empty()
                .withUser(UUID.randomUUID(), "john_doe", "shared@example.com");
            
            ActionResult<UserState> result = UserActions.register(
                state, UUID.randomUUID(), "jane_doe", "shared@example.com"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError()).hasValue("Email already exists");
        }
        
        @Test
        @DisplayName("el estado original no se modifica (inmutabilidad)")
        void shouldNotMutateOriginalState() {
            UserState originalState = UserState.empty();
            UUID userId = UUID.randomUUID();
            
            UserActions.register(originalState, userId, "john_doe", "john@example.com");
            
            // El estado original sigue vacío
            assertThat(originalState.count()).isEqualTo(0);
            assertThat(originalState.hasUser(userId)).isFalse();
        }
    }
    
    @Nested
    @DisplayName("delete")
    class Delete {
        
        @Test
        @DisplayName("debe eliminar usuario existente")
        void shouldDeleteExistingUser() {
            UUID userId = UUID.randomUUID();
            UserState state = UserState.empty()
                .withUser(userId, "john_doe", "john@example.com");
            
            ActionResult<UserState> result = UserActions.delete(state, userId);
            
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getNewState()).hasValueSatisfying(newState -> {
                assertThat(newState.hasUser(userId)).isFalse();
                assertThat(newState.hasUsername("john_doe")).isFalse();
                assertThat(newState.hasEmail("john@example.com")).isFalse();
                assertThat(newState.count()).isEqualTo(0);
            });
        }
        
        @Test
        @DisplayName("debe fallar al eliminar usuario inexistente")
        void shouldFailWhenUserNotFound() {
            UserState state = UserState.empty();
            
            ActionResult<UserState> result = UserActions.delete(state, UUID.randomUUID());
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError()).hasValue("User not found");
        }
        
        @Test
        @DisplayName("debe liberar username después de eliminar")
        void shouldFreeUsernameAfterDelete() {
            UUID userId1 = UUID.randomUUID();
            UUID userId2 = UUID.randomUUID();
            
            // Crear usuario
            UserState state1 = UserState.empty()
                .withUser(userId1, "recyclable", "first@example.com");
            
            // Eliminar usuario
            ActionResult<UserState> deleteResult = UserActions.delete(state1, userId1);
            UserState state2 = deleteResult.getNewState().orElseThrow();
            
            // Registrar nuevo usuario con mismo username
            ActionResult<UserState> registerResult = UserActions.register(
                state2, userId2, "recyclable", "second@example.com"
            );
            
            assertThat(registerResult.isSuccess()).isTrue();
        }
    }
    
    @Nested
    @DisplayName("findByEmail")
    class FindByEmail {
        
        @Test
        @DisplayName("debe encontrar usuario por email")
        void shouldFindUserByEmail() {
            UUID userId = UUID.randomUUID();
            UserState state = UserState.empty()
                .withUser(userId, "john_doe", "john@example.com");
            
            ActionResult<UserState> result = UserActions.findByEmail(state, "john@example.com");
            
            assertThat(result.isSuccess()).isTrue();
            // El estado no cambia (es una query)
            assertThat(result.getNewState()).hasValue(state);
        }
        
        @Test
        @DisplayName("debe fallar cuando no existe el email")
        void shouldFailWhenEmailNotFound() {
            UserState state = UserState.empty();
            
            ActionResult<UserState> result = UserActions.findByEmail(state, "unknown@example.com");
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError()).hasValue("User not found");
        }
    }
    
    @Nested
    @DisplayName("Operational Principle")
    class OperationalPrinciple {
        
        @Test
        @DisplayName("después de register, findByEmail debe encontrar el usuario")
        void afterRegisterFindByEmailShouldWork() {
            // Según el paper:
            // operational principle
            //   after register [user: x, name: "john", email: "j@e.com"]
            //   then findByEmail [email: "j@e.com"] => [user: x]
            
            UUID userId = UUID.randomUUID();
            String email = "john@example.com";
            
            // After register
            UserState state = UserState.empty();
            ActionResult<UserState> registerResult = UserActions.register(
                state, userId, "john_doe", email
            );
            UserState stateAfterRegister = registerResult.getNewState().orElseThrow();
            
            // Then findByEmail works
            ActionResult<UserState> findResult = UserActions.findByEmail(
                stateAfterRegister, email
            );
            
            assertThat(findResult.isSuccess()).isTrue();
        }
        
        @Test
        @DisplayName("después de delete, findByEmail debe fallar")
        void afterDeleteFindByEmailShouldFail() {
            UUID userId = UUID.randomUUID();
            String email = "john@example.com";
            
            // Crear y luego eliminar
            UserState state = UserState.empty()
                .withUser(userId, "john_doe", email);
            
            ActionResult<UserState> deleteResult = UserActions.delete(state, userId);
            UserState stateAfterDelete = deleteResult.getNewState().orElseThrow();
            
            // findByEmail debe fallar
            ActionResult<UserState> findResult = UserActions.findByEmail(
                stateAfterDelete, email
            );
            
            assertThat(findResult.isSuccess()).isFalse();
        }
    }
}
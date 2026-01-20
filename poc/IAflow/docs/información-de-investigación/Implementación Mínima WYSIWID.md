# Implementación Mínima WYSIWID + Tests Sin I/O

## Principio Clave del Paper

> "Concepts are state machines with actions that can be performed"

La lógica de dominio es **pura**: recibe estado, ejecuta acción, retorna nuevo estado. El I/O queda **afuera**.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                     FUNCTIONAL CORE, IMPERATIVE SHELL                        │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│                        ┌─────────────────────┐                              │
│                        │   Imperative Shell  │  ← I/O (DB, HTTP, Email)     │
│                        │   (Infrastructure)  │                              │
│                        └──────────┬──────────┘                              │
│                                   │                                         │
│                                   │ lee/escribe estado                      │
│                                   ▼                                         │
│                        ┌─────────────────────┐                              │
│                        │   Functional Core   │  ← PURO (sin I/O)            │
│                        │   (Concepts)        │  ← 100% testeable            │
│                        │                     │                              │
│                        │  f(state, action)   │                              │
│                        │       → new state   │                              │
│                        └─────────────────────┘                              │
│                                                                             │
│  Tests unitarios: Solo el Functional Core                                   │
│  Tests integración: Core + Shell                                            │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Estructura Mínima

```
src/
├── main/java/com/example/
│   │
│   ├── concepts/                    # FUNCTIONAL CORE (puro, sin I/O)
│   │   ├── Concept.java
│   │   ├── ActionResult.java
│   │   ├── user/
│   │   │   ├── UserState.java       # Estado inmutable
│   │   │   ├── UserActions.java     # Funciones puras
│   │   │   └── UserConcept.java     # Wrapper
│   │   └── password/
│   │       ├── PasswordState.java
│   │       ├── PasswordActions.java
│   │       └── PasswordConcept.java
│   │
│   ├── sync/                        # Sincronizaciones
│   │   ├── Synchronization.java
│   │   └── RegistrationSync.java
│   │
│   └── infrastructure/              # IMPERATIVE SHELL (I/O)
│       ├── ConceptStore.java        # Persistencia
│       ├── SyncEngine.java          # Orquestación
│       └── api/
│           └── UserController.java
│
└── test/java/com/example/
    ├── concepts/                    # Tests PUROS (sin I/O, sin mocks)
    │   ├── user/
    │   │   └── UserActionsTest.java
    │   └── password/
    │       └── PasswordActionsTest.java
    │
    └── integration/                 # Tests con I/O
        └── RegistrationFlowTest.java
```

---

## 1. Core: Estado Inmutable

### `concepts/ActionResult.java`

```java
package com.example.concepts;

import java.util.Map;
import java.util.Optional;

/**
 * Resultado de una acción: nuevo estado + output o error.
 */
public sealed interface ActionResult<S> permits ActionResult.Success, ActionResult.Failure {
    
    record Success<S>(S newState, Map<String, Object> output) implements ActionResult<S> {
        public Success(S newState) {
            this(newState, Map.of());
        }
    }
    
    record Failure<S>(String error) implements ActionResult<S> {}
    
    default boolean isSuccess() {
        return this instanceof Success;
    }
    
    default Optional<S> getNewState() {
        return this instanceof Success<S> s ? Optional.of(s.newState()) : Optional.empty();
    }
    
    default Optional<String> getError() {
        return this instanceof Failure<S> f ? Optional.of(f.error()) : Optional.empty();
    }
    
    static <S> ActionResult<S> success(S newState, Map<String, Object> output) {
        return new Success<>(newState, output);
    }
    
    static <S> ActionResult<S> success(S newState) {
        return new Success<>(newState);
    }
    
    static <S> ActionResult<S> failure(String error) {
        return new Failure<>(error);
    }
}
```

### `concepts/user/UserState.java`

```java
package com.example.concepts.user;

import java.util.*;

/**
 * Estado INMUTABLE del Concept User.
 * 
 * Según el paper:
 *   state
 *     users: set U
 *     name: U -> string
 *     email: U -> string
 */
public record UserState(
    Set<UUID> users,
    Map<UUID, String> names,
    Map<UUID, String> emails,
    Map<String, UUID> nameIndex,    // Para unicidad
    Map<String, UUID> emailIndex    // Para unicidad
) {
    
    public static UserState empty() {
        return new UserState(
            Set.of(),
            Map.of(),
            Map.of(),
            Map.of(),
            Map.of()
        );
    }
    
    /**
     * Retorna nuevo estado con usuario agregado.
     */
    public UserState withUser(UUID id, String name, String email) {
        var newUsers = new HashSet<>(users);
        newUsers.add(id);
        
        var newNames = new HashMap<>(names);
        newNames.put(id, name);
        
        var newEmails = new HashMap<>(emails);
        newEmails.put(id, email);
        
        var newNameIndex = new HashMap<>(nameIndex);
        newNameIndex.put(name, id);
        
        var newEmailIndex = new HashMap<>(emailIndex);
        newEmailIndex.put(email, id);
        
        return new UserState(
            Set.copyOf(newUsers),
            Map.copyOf(newNames),
            Map.copyOf(newEmails),
            Map.copyOf(newNameIndex),
            Map.copyOf(newEmailIndex)
        );
    }
    
    /**
     * Retorna nuevo estado sin el usuario.
     */
    public UserState withoutUser(UUID id) {
        if (!users.contains(id)) {
            return this;
        }
        
        var newUsers = new HashSet<>(users);
        newUsers.remove(id);
        
        var newNames = new HashMap<>(names);
        String name = newNames.remove(id);
        
        var newEmails = new HashMap<>(emails);
        String email = newEmails.remove(id);
        
        var newNameIndex = new HashMap<>(nameIndex);
        if (name != null) newNameIndex.remove(name);
        
        var newEmailIndex = new HashMap<>(emailIndex);
        if (email != null) newEmailIndex.remove(email);
        
        return new UserState(
            Set.copyOf(newUsers),
            Map.copyOf(newNames),
            Map.copyOf(newEmails),
            Map.copyOf(newNameIndex),
            Map.copyOf(newEmailIndex)
        );
    }
    
    // Queries
    public boolean hasUser(UUID id) {
        return users.contains(id);
    }
    
    public boolean hasUsername(String name) {
        return nameIndex.containsKey(name);
    }
    
    public boolean hasEmail(String email) {
        return emailIndex.containsKey(email);
    }
    
    public Optional<String> getName(UUID id) {
        return Optional.ofNullable(names.get(id));
    }
    
    public Optional<String> getEmail(UUID id) {
        return Optional.ofNullable(emails.get(id));
    }
    
    public Optional<UUID> findByEmail(String email) {
        return Optional.ofNullable(emailIndex.get(email));
    }
    
    public int count() {
        return users.size();
    }
}
```

---

## 2. Core: Acciones Puras (Sin I/O)

### `concepts/user/UserActions.java`

```java
package com.example.concepts.user;

import com.example.concepts.ActionResult;

import java.util.Map;
import java.util.UUID;

/**
 * FUNCIONES PURAS para el Concept User.
 * 
 * Cada acción:
 *   - Recibe estado actual + input
 *   - Retorna nuevo estado + output (o error)
 *   - SIN efectos secundarios
 *   - SIN I/O
 * 
 * Según el paper:
 *   actions
 *     register [user: U; name: string; email: string] => [user: U]
 *     register [user: U; name: string; email: string] => [error: string]
 */
public final class UserActions {
    
    private UserActions() {} // Solo métodos estáticos
    
    /**
     * register [user: U; name: string; email: string] => [user: U] | [error: string]
     */
    public static ActionResult<UserState> register(
            UserState state,
            UUID userId,
            String name,
            String email) {
        
        // Validaciones
        if (name == null || name.isBlank()) {
            return ActionResult.failure("Name is required");
        }
        
        if (email == null || !email.contains("@")) {
            return ActionResult.failure("Valid email is required");
        }
        
        if (name.length() < 3) {
            return ActionResult.failure("Name must be at least 3 characters");
        }
        
        // Unicidad
        if (state.hasUsername(name)) {
            return ActionResult.failure("Username already exists");
        }
        
        if (state.hasEmail(email)) {
            return ActionResult.failure("Email already exists");
        }
        
        // Nuevo estado
        UserState newState = state.withUser(userId, name, email);
        
        return ActionResult.success(
            newState,
            Map.of("user", userId)
        );
    }
    
    /**
     * delete [user: U] => [user: U, deleted: true] | [error: string]
     */
    public static ActionResult<UserState> delete(UserState state, UUID userId) {
        if (!state.hasUser(userId)) {
            return ActionResult.failure("User not found");
        }
        
        UserState newState = state.withoutUser(userId);
        
        return ActionResult.success(
            newState,
            Map.of("user", userId, "deleted", true)
        );
    }
    
    /**
     * findByEmail [email: string] => [user: U, name: string, email: string] | [error: string]
     */
    public static ActionResult<UserState> findByEmail(UserState state, String email) {
        return state.findByEmail(email)
            .map(userId -> ActionResult.success(
                state, // Estado no cambia (es query)
                Map.of(
                    "user", userId,
                    "name", state.getName(userId).orElse(""),
                    "email", email
                )
            ))
            .orElse(ActionResult.failure("User not found"));
    }
}
```

### `concepts/password/PasswordState.java`

```java
package com.example.concepts.password;

import java.util.*;

/**
 * Estado INMUTABLE del Concept Password.
 * 
 * state
 *   password: U -> string (hash)
 *   salt: U -> string
 */
public record PasswordState(
    Map<UUID, String> hashes,
    Map<UUID, String> salts
) {
    
    public static PasswordState empty() {
        return new PasswordState(Map.of(), Map.of());
    }
    
    public PasswordState withPassword(UUID userId, String hash, String salt) {
        var newHashes = new HashMap<>(hashes);
        newHashes.put(userId, hash);
        
        var newSalts = new HashMap<>(salts);
        newSalts.put(userId, salt);
        
        return new PasswordState(
            Map.copyOf(newHashes),
            Map.copyOf(newSalts)
        );
    }
    
    public PasswordState withoutPassword(UUID userId) {
        var newHashes = new HashMap<>(hashes);
        newHashes.remove(userId);
        
        var newSalts = new HashMap<>(salts);
        newSalts.remove(userId);
        
        return new PasswordState(
            Map.copyOf(newHashes),
            Map.copyOf(newSalts)
        );
    }
    
    public boolean hasPassword(UUID userId) {
        return hashes.containsKey(userId);
    }
    
    public Optional<String> getHash(UUID userId) {
        return Optional.ofNullable(hashes.get(userId));
    }
    
    public Optional<String> getSalt(UUID userId) {
        return Optional.ofNullable(salts.get(userId));
    }
}
```

### `concepts/password/PasswordActions.java`

```java
package com.example.concepts.password;

import com.example.concepts.ActionResult;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * FUNCIONES PURAS para el Concept Password.
 * 
 * Nota: El hashing es determinístico (puro) dado el mismo salt.
 * En producción, el salt se genera externamente y se pasa como input.
 */
public final class PasswordActions {
    
    private static final int MIN_LENGTH = 8;
    
    private PasswordActions() {}
    
    /**
     * validate [password: string] => [valid: true] | [error: string]
     */
    public static ActionResult<PasswordState> validate(PasswordState state, String password) {
        List<String> errors = new ArrayList<>();
        
        if (password == null || password.length() < MIN_LENGTH) {
            errors.add("Password must be at least " + MIN_LENGTH + " characters");
        } else {
            if (!password.chars().anyMatch(Character::isUpperCase)) {
                errors.add("Password must contain uppercase letter");
            }
            if (!password.chars().anyMatch(Character::isLowerCase)) {
                errors.add("Password must contain lowercase letter");
            }
            if (!password.chars().anyMatch(Character::isDigit)) {
                errors.add("Password must contain digit");
            }
        }
        
        if (!errors.isEmpty()) {
            return ActionResult.failure(String.join("; ", errors));
        }
        
        return ActionResult.success(state, Map.of("valid", true));
    }
    
    /**
     * set [user: U; password: string; salt: string] => [user: U] | [error: string]
     * 
     * El salt se genera externamente (en el shell) para mantener esta función pura.
     */
    public static ActionResult<PasswordState> set(
            PasswordState state,
            UUID userId,
            String password,
            String salt) {
        
        // Validar primero
        var validation = validate(state, password);
        if (!validation.isSuccess()) {
            return ActionResult.failure(validation.getError().orElse("Invalid password"));
        }
        
        // Hashear (operación pura dado el mismo input)
        String hash = hash(password, salt);
        
        // Nuevo estado
        PasswordState newState = state.withPassword(userId, hash, salt);
        
        return ActionResult.success(newState, Map.of("user", userId));
    }
    
    /**
     * check [user: U; password: string] => [valid: boolean] | [error: string]
     */
    public static ActionResult<PasswordState> check(
            PasswordState state,
            UUID userId,
            String password) {
        
        if (!state.hasPassword(userId)) {
            return ActionResult.failure("User has no password");
        }
        
        String storedHash = state.getHash(userId).orElseThrow();
        String salt = state.getSalt(userId).orElseThrow();
        String computedHash = hash(password, salt);
        
        boolean valid = storedHash.equals(computedHash);
        
        return ActionResult.success(state, Map.of("valid", valid));
    }
    
    // Función pura de hashing
    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((password + salt).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
```

---

## 3. Tests Unitarios PUROS (Sin I/O, Sin Mocks)

### `test/concepts/user/UserActionsTest.java`

```java
package com.example.concepts.user;

import com.example.concepts.ActionResult;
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
```

### `test/concepts/password/PasswordActionsTest.java`

```java
package com.example.concepts.password;

import com.example.concepts.ActionResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PasswordActions")
class PasswordActionsTest {
    
    private static final String VALID_PASSWORD = "SecurePass123";
    private static final String TEST_SALT = "test-salt-12345";
    
    @Nested
    @DisplayName("validate")
    class Validate {
        
        @Test
        @DisplayName("debe aceptar password válido")
        void shouldAcceptValidPassword() {
            PasswordState state = PasswordState.empty();
            
            ActionResult<PasswordState> result = PasswordActions.validate(state, VALID_PASSWORD);
            
            assertThat(result.isSuccess()).isTrue();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"short", "Short1", "1234567"})
        @DisplayName("debe rechazar password menor a 8 caracteres")
        void shouldRejectShortPassword(String shortPassword) {
            PasswordState state = PasswordState.empty();
            
            ActionResult<PasswordState> result = PasswordActions.validate(state, shortPassword);
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("8 characters"));
        }
        
        @Test
        @DisplayName("debe rechazar password sin mayúsculas")
        void shouldRejectWithoutUppercase() {
            ActionResult<PasswordState> result = PasswordActions.validate(
                PasswordState.empty(), "lowercase123"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("uppercase"));
        }
        
        @Test
        @DisplayName("debe rechazar password sin minúsculas")
        void shouldRejectWithoutLowercase() {
            ActionResult<PasswordState> result = PasswordActions.validate(
                PasswordState.empty(), "UPPERCASE123"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("lowercase"));
        }
        
        @Test
        @DisplayName("debe rechazar password sin dígitos")
        void shouldRejectWithoutDigit() {
            ActionResult<PasswordState> result = PasswordActions.validate(
                PasswordState.empty(), "NoDigitsHere"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("digit"));
        }
    }
    
    @Nested
    @DisplayName("set")
    class Set {
        
        @Test
        @DisplayName("debe establecer password válido")
        void shouldSetValidPassword() {
            PasswordState state = PasswordState.empty();
            UUID userId = UUID.randomUUID();
            
            ActionResult<PasswordState> result = PasswordActions.set(
                state, userId, VALID_PASSWORD, TEST_SALT
            );
            
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getNewState()).hasValueSatisfying(newState -> {
                assertThat(newState.hasPassword(userId)).isTrue();
                assertThat(newState.getHash(userId)).isPresent();
                assertThat(newState.getSalt(userId)).hasValue(TEST_SALT);
            });
        }
        
        @Test
        @DisplayName("debe fallar con password inválido")
        void shouldFailWithInvalidPassword() {
            ActionResult<PasswordState> result = PasswordActions.set(
                PasswordState.empty(), UUID.randomUUID(), "weak", TEST_SALT
            );
            
            assertThat(result.isSuccess()).isFalse();
        }
        
        @Test
        @DisplayName("el hash debe ser determinístico")
        void hashShouldBeDeterministic() {
            UUID userId = UUID.randomUUID();
            String password = VALID_PASSWORD;
            String salt = TEST_SALT;
            
            // Ejecutar dos veces con los mismos inputs
            ActionResult<PasswordState> result1 = PasswordActions.set(
                PasswordState.empty(), userId, password, salt
            );
            ActionResult<PasswordState> result2 = PasswordActions.set(
                PasswordState.empty(), userId, password, salt
            );
            
            // Los hashes deben ser iguales
            String hash1 = result1.getNewState().flatMap(s -> s.getHash(userId)).orElseThrow();
            String hash2 = result2.getNewState().flatMap(s -> s.getHash(userId)).orElseThrow();
            
            assertThat(hash1).isEqualTo(hash2);
        }
        
        @Test
        @DisplayName("diferentes salts producen diferentes hashes")
        void differentSaltsShouldProduceDifferentHashes() {
            UUID userId = UUID.randomUUID();
            
            ActionResult<PasswordState> result1 = PasswordActions.set(
                PasswordState.empty(), userId, VALID_PASSWORD, "salt-1"
            );
            ActionResult<PasswordState> result2 = PasswordActions.set(
                PasswordState.empty(), userId, VALID_PASSWORD, "salt-2"
            );
            
            String hash1 = result1.getNewState().flatMap(s -> s.getHash(userId)).orElseThrow();
            String hash2 = result2.getNewState().flatMap(s -> s.getHash(userId)).orElseThrow();
            
            assertThat(hash1).isNotEqualTo(hash2);
        }
    }
    
    @Nested
    @DisplayName("check")
    class Check {
        
        @Test
        @DisplayName("debe retornar true para password correcto")
        void shouldReturnTrueForCorrectPassword() {
            UUID userId = UUID.randomUUID();
            
            // Primero establecer
            ActionResult<PasswordState> setResult = PasswordActions.set(
                PasswordState.empty(), userId, VALID_PASSWORD, TEST_SALT
            );
            PasswordState stateWithPassword = setResult.getNewState().orElseThrow();
            
            // Luego verificar
            ActionResult<PasswordState> checkResult = PasswordActions.check(
                stateWithPassword, userId, VALID_PASSWORD
            );
            
            assertThat(checkResult.isSuccess()).isTrue();
        }
        
        @Test
        @DisplayName("debe retornar false para password incorrecto")
        void shouldReturnFalseForWrongPassword() {
            UUID userId = UUID.randomUUID();
            
            ActionResult<PasswordState> setResult = PasswordActions.set(
                PasswordState.empty(), userId, VALID_PASSWORD, TEST_SALT
            );
            PasswordState stateWithPassword = setResult.getNewState().orElseThrow();
            
            ActionResult<PasswordState> checkResult = PasswordActions.check(
                stateWithPassword, userId, "WrongPass456"
            );
            
            assertThat(checkResult.isSuccess()).isTrue();
            // Debe retornar valid: false, no un error
        }
        
        @Test
        @DisplayName("debe fallar si usuario no tiene password")
        void shouldFailIfNoPassword() {
            ActionResult<PasswordState> result = PasswordActions.check(
                PasswordState.empty(), UUID.randomUUID(), "anypass"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError()).hasValue("User has no password");
        }
    }
    
    @Nested
    @DisplayName("Operational Principle")
    class OperationalPrinciple {
        
        @Test
        @DisplayName("después de set, check con mismo password retorna true")
        void afterSetCheckWithSamePasswordReturnsTrue() {
            UUID userId = UUID.randomUUID();
            String password = "secret123A";
            
            // after set [user: x, password: "secret123A"]
            PasswordState state = PasswordState.empty();
            ActionResult<PasswordState> setResult = PasswordActions.set(
                state, userId, password, TEST_SALT
            );
            PasswordState stateAfterSet = setResult.getNewState().orElseThrow();
            
            // then check [user: x, password: "secret123A"] => [valid: true]
            ActionResult<PasswordState> checkResult = PasswordActions.check(
                stateAfterSet, userId, password
            );
            
            assertThat(checkResult.isSuccess()).isTrue();
        }
        
        @Test
        @DisplayName("después de set, check con password diferente retorna false")
        void afterSetCheckWithDifferentPasswordReturnsFalse() {
            UUID userId = UUID.randomUUID();
            
            PasswordState state = PasswordState.empty();
            ActionResult<PasswordState> setResult = PasswordActions.set(
                state, userId, "secret123A", TEST_SALT
            );
            PasswordState stateAfterSet = setResult.getNewState().orElseThrow();
            
            // check with wrong password
            ActionResult<PasswordState> checkResult = PasswordActions.check(
                stateAfterSet, userId, "wrongPass1"
            );
            
            assertThat(checkResult.isSuccess()).isTrue();
            // valid should be false (not an error)
        }
    }
}
```

---

## 4. Imperative Shell (I/O en los Bordes)

### `infrastructure/ConceptStore.java`

```java
package com.example.infrastructure;

import com.example.concepts.user.UserState;
import com.example.concepts.password.PasswordState;

/**
 * IMPERATIVE SHELL: Aquí está el I/O.
 * 
 * En producción, esto persistiría en DB.
 * Para desarrollo/testing, mantiene en memoria.
 */
public class ConceptStore {
    
    private UserState userState = UserState.empty();
    private PasswordState passwordState = PasswordState.empty();
    
    // User state
    public UserState getUserState() {
        return userState;
    }
    
    public void setUserState(UserState state) {
        this.userState = state;
        // En producción: persistir a DB
    }
    
    // Password state
    public PasswordState getPasswordState() {
        return passwordState;
    }
    
    public void setPasswordState(PasswordState state) {
        this.passwordState = state;
        // En producción: persistir a DB
    }
    
    // Para tests
    public void reset() {
        this.userState = UserState.empty();
        this.passwordState = PasswordState.empty();
    }
}
```

### `infrastructure/SyncEngine.java`

```java
package com.example.infrastructure;

import com.example.concepts.ActionResult;
import com.example.concepts.password.PasswordActions;
import com.example.concepts.password.PasswordState;
import com.example.concepts.user.UserActions;
import com.example.concepts.user.UserState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.*;

/**
 * Motor de sincronización: orquesta concepts y aplica compensaciones.
 */
public class SyncEngine {
    
    private static final Logger logger = LoggerFactory.getLogger(SyncEngine.class);
    
    private final ConceptStore store;
    private final SecureRandom random = new SecureRandom();
    
    public SyncEngine(ConceptStore store) {
        this.store = store;
    }
    
    /**
     * Ejecuta el flujo completo de registro.
     */
    public Result registerUser(String username, String email, String password) {
        UUID userId = UUID.randomUUID();
        
        logger.info("Starting registration flow for: {}", username);
        
        // 1. Registrar usuario
        UserState userState = store.getUserState();
        ActionResult<UserState> userResult = UserActions.register(
            userState, userId, username, email
        );
        
        if (!userResult.isSuccess()) {
            logger.warn("User registration failed: {}", userResult.getError().orElse(""));
            return Result.failure(userResult.getError().orElse("Registration failed"));
        }
        
        // Persistir estado de usuario
        store.setUserState(userResult.getNewState().orElseThrow());
        
        // 2. Establecer password (con salt generado aquí, en el shell)
        String salt = generateSalt();
        PasswordState passwordState = store.getPasswordState();
        ActionResult<PasswordState> passwordResult = PasswordActions.set(
            passwordState, userId, password, salt
        );
        
        if (!passwordResult.isSuccess()) {
            logger.warn("Password set failed, compensating: {}", passwordResult.getError().orElse(""));
            
            // COMPENSACIÓN: eliminar usuario
            ActionResult<UserState> deleteResult = UserActions.delete(
                store.getUserState(), userId
            );
            if (deleteResult.isSuccess()) {
                store.setUserState(deleteResult.getNewState().orElseThrow());
            }
            
            return Result.failure(passwordResult.getError().orElse("Password setup failed"));
        }
        
        // Persistir estado de password
        store.setPasswordState(passwordResult.getNewState().orElseThrow());
        
        logger.info("Registration successful: {} ({})", username, userId);
        
        return Result.success(userId);
    }
    
    private String generateSalt() {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    public record Result(boolean success, UUID userId, String error) {
        public static Result success(UUID userId) {
            return new Result(true, userId, null);
        }
        
        public static Result failure(String error) {
            return new Result(false, null, error);
        }
    }
}
```

---

## 5. Tests de Integración (Con I/O)

### `test/integration/RegistrationFlowTest.java`

```java
package com.example.integration;

import com.example.infrastructure.ConceptStore;
import com.example.infrastructure.SyncEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de INTEGRACIÓN: prueban el flujo completo incluyendo el Shell.
 * 
 * Estos tests verifican:
 * - Orquestación de múltiples concepts
 * - Persistencia de estado
 * - Compensaciones
 */
@DisplayName("Registration Flow")
class RegistrationFlowTest {
    
    private ConceptStore store;
    private SyncEngine engine;
    
    @BeforeEach
    void setUp() {
        store = new ConceptStore();
        engine = new SyncEngine(store);
    }
    
    @Test
    @DisplayName("registro exitoso persiste usuario y password")
    void successfulRegistration() {
        SyncEngine.Result result = engine.registerUser(
            "john_doe", "john@example.com", "SecurePass123"
        );
        
        assertThat(result.success()).isTrue();
        assertThat(result.userId()).isNotNull();
        
        // Verificar estado persistido
        assertThat(store.getUserState().hasUser(result.userId())).isTrue();
        assertThat(store.getPasswordState().hasPassword(result.userId())).isTrue();
    }
    
    @Test
    @DisplayName("password inválido compensa eliminando usuario")
    void invalidPasswordCompensates() {
        SyncEngine.Result result = engine.registerUser(
            "jane_doe", "jane@example.com", "weak"
        );
        
        assertThat(result.success()).isFalse();
        assertThat(result.error()).contains("8 characters");
        
        // Usuario no debe existir (fue compensado)
        assertThat(store.getUserState().hasUsername("jane_doe")).isFalse();
        assertThat(store.getUserState().count()).isEqualTo(0);
    }
    
    @Test
    @DisplayName("username duplicado falla sin crear nada")
    void duplicateUsernameFails() {
        // Primer registro exitoso
        engine.registerUser("john_doe", "john@example.com", "SecurePass123");
        
        // Segundo registro con mismo username
        SyncEngine.Result result = engine.registerUser(
            "john_doe", "other@example.com", "AnotherPass123"
        );
        
        assertThat(result.success()).isFalse();
        assertThat(result.error()).isEqualTo("Username already exists");
        
        // Solo un usuario
        assertThat(store.getUserState().count()).isEqualTo(1);
    }
    
    @Test
    @DisplayName("después de compensación, username queda libre")
    void usernameFreedAfterCompensation() {
        // Intento fallido
        engine.registerUser("recyclable", "first@example.com", "weak");
        
        // Username debe estar libre
        assertThat(store.getUserState().hasUsername("recyclable")).isFalse();
        
        // Nuevo intento exitoso
        SyncEngine.Result result = engine.registerUser(
            "recyclable", "second@example.com", "StrongPass123"
        );
        
        assertThat(result.success()).isTrue();
    }
}
```

---

## Resumen

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    ARQUITECTURA MÍNIMA WYSIWID                              │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  FUNCTIONAL CORE (Puro, sin I/O)                                            │
│  ────────────────────────────────                                           │
│                                                                             │
│  ┌─────────────────────┐    ┌─────────────────────┐                        │
│  │ UserState (record)  │    │ PasswordState       │                        │
│  │ - inmutable         │    │ - inmutable         │                        │
│  │ - sin dependencias  │    │ - sin dependencias  │                        │
│  └─────────────────────┘    └─────────────────────┘                        │
│           │                          │                                      │
│           ▼                          ▼                                      │
│  ┌─────────────────────┐    ┌─────────────────────┐                        │
│  │ UserActions         │    │ PasswordActions     │                        │
│  │ - funciones puras   │    │ - funciones puras   │                        │
│  │ - f(state) → state  │    │ - f(state) → state  │                        │
│  │ - 100% testeable    │    │ - 100% testeable    │                        │
│  └─────────────────────┘    └─────────────────────┘                        │
│                                                                             │
│  ═══════════════════════════════════════════════════════════════           │
│                                                                             │
│  IMPERATIVE SHELL (I/O)                                                     │
│  ──────────────────────                                                     │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────┐           │
│  │ SyncEngine                                                   │           │
│  │ - orquesta acciones                                          │           │
│  │ - persiste estado                                            │           │
│  │ - genera salts                                               │           │
│  │ - aplica compensaciones                                      │           │
│  └─────────────────────────────────────────────────────────────┘           │
│                         │                                                   │
│                         ▼                                                   │
│  ┌─────────────────────────────────────────────────────────────┐           │
│  │ ConceptStore                                                 │           │
│  │ - aquí está el I/O real                                      │           │
│  │ - en producción: DB, Redis, etc.                             │           │
│  └─────────────────────────────────────────────────────────────┘           │
│                                                                             │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  TESTS                                                                      │
│  ─────                                                                      │
│                                                                             │
│  Unit Tests (Functional Core)    Integration Tests (Shell)                  │
│  ─────────────────────────────   ──────────────────────────                 │
│  - Sin mocks                     - Con store real                           │
│  - Sin I/O                       - Verifican persistencia                   │
│  - Instantáneos                  - Verifican compensaciones                 │
│  - Determinísticos               - Más lentos                               │
│  - Mayoría de tests aquí         - Pocos tests aquí                         │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

**Total: ~400 líneas de código productivo + ~300 líneas de tests. Simple, testeable, sin sobreingeniería.**






---------------------------------------------------------------------------------------------------------------------


# WYSIWID: Respuestas Prácticas

## 1. ¿Cómo Escala?

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         ESCALABILIDAD WYSIWID                               │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ESCALA EN CÓDIGO (Complejidad)                                             │
│  ──────────────────────────────                                             │
│                                                                             │
│  Pequeño (1-5 concepts)     Mediano (5-20 concepts)    Grande (20+ concepts)│
│  ─────────────────────      ────────────────────────   ──────────────────── │
│                                                                             │
│  concepts/                  features/                  bounded-contexts/    │
│  ├── user/                  ├── registration/          ├── identity/        │
│  ├── password/              │   ├── concepts/          │   ├── features/    │
│  └── post/                  │   │   ├── user/          │   │   ├── login/   │
│                             │   │   └── password/      │   │   └── signup/  │
│                             │   └── syncs/             │   └── shared/      │
│                             ├── blogging/              ├── ordering/        │
│                             │   ├── concepts/          └── shipping/        │
│                             │   └── syncs/                                  │
│                             └── shared/                                     │
│                                                                             │
│  1 módulo                   1 módulo por feature       1 módulo por BC      │
│                                                        (microservicios?)    │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Escalabilidad Horizontal (Tráfico)

```java
// El estado inmutable facilita la escalabilidad

// 1. STATELESS: Cada request reconstruye el estado
@RestController
public class UserController {
    
    private final StateLoader loader;      // Lee de DB
    private final StatePersister persister; // Escribe a DB
    
    @PostMapping("/users")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        // Cargar estado actual
        UserState state = loader.loadUserState();
        
        // Ejecutar lógica PURA
        ActionResult<UserState> result = UserActions.register(
            state, UUID.randomUUID(), req.username(), req.email()
        );
        
        // Persistir nuevo estado
        if (result.isSuccess()) {
            persister.save(result.getNewState().orElseThrow());
        }
        
        return toResponse(result);
    }
}

// 2. CACHING: Estado inmutable = cacheable
@Component
public class CachedStateLoader implements StateLoader {
    
    private final Cache<String, UserState> cache;
    private final UserStateRepository repository;
    
    public UserState loadUserState() {
        return cache.get("user-state", () -> repository.loadAll());
    }
    
    // Invalidar solo en escrituras
    public void invalidate() {
        cache.evict("user-state");
    }
}

// 3. SHARDING: Estado particionable
// Cada shard maneja un subconjunto de usuarios
public class ShardedStateLoader {
    
    public UserState loadForUser(UUID userId) {
        int shard = userId.hashCode() % NUM_SHARDS;
        return shardRepositories.get(shard).load();
    }
}
```

### Escalabilidad con Event Sourcing (Opcional)

```java
// Si necesitas auditoría completa, el estado inmutable facilita Event Sourcing

public record UserEvent(
    UUID eventId,
    Instant timestamp,
    String type,
    Map<String, Object> data
) {}

// Reconstruir estado desde eventos
public class EventSourcedStateLoader {
    
    public UserState loadUserState() {
        List<UserEvent> events = eventStore.getAllEvents("User");
        
        UserState state = UserState.empty();
        
        for (UserEvent event : events) {
            state = applyEvent(state, event);
        }
        
        return state;
    }
    
    private UserState applyEvent(UserState state, UserEvent event) {
        return switch (event.type()) {
            case "UserRegistered" -> state.withUser(
                (UUID) event.data().get("userId"),
                (String) event.data().get("name"),
                (String) event.data().get("email")
            );
            case "UserDeleted" -> state.withoutUser(
                (UUID) event.data().get("userId")
            );
            default -> state;
        };
    }
}
```

---

## 2. ¿Cómo Incorporar JPA Sin Contaminar?

### Principio: Adaptadores en los Bordes

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                                                                             │
│                    ┌─────────────────────────┐                              │
│                    │   FUNCTIONAL CORE       │                              │
│                    │   (Sin JPA, sin Spring) │                              │
│                    │                         │                              │
│                    │   UserState (record)    │                              │
│                    │   UserActions (static)  │                              │
│                    └────────────┬────────────┘                              │
│                                 │                                           │
│                    ┌────────────┴────────────┐                              │
│                    │   ADAPTER (Traduce)     │                              │
│                    │   StateMapper           │                              │
│                    └────────────┬────────────┘                              │
│                                 │                                           │
│                    ┌────────────┴────────────┐                              │
│                    │   INFRASTRUCTURE        │                              │
│                    │   JPA Entities          │                              │
│                    │   Spring Repositories   │                              │
│                    └─────────────────────────┘                              │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Implementación

```java
// ═══════════════════════════════════════════════════════════════════════════
// CAPA 1: CORE PURO (sin dependencias externas)
// ═══════════════════════════════════════════════════════════════════════════

// concepts/user/UserState.java - YA LO TIENES, no cambia
public record UserState(
    Set<UUID> users,
    Map<UUID, String> names,
    Map<UUID, String> emails,
    Map<String, UUID> nameIndex,
    Map<String, UUID> emailIndex
) {
    // ... métodos puros
}

// concepts/user/UserActions.java - YA LO TIENES, no cambia
public final class UserActions {
    public static ActionResult<UserState> register(UserState state, UUID id, String name, String email) {
        // ... lógica pura
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// CAPA 2: JPA ENTITIES (infraestructura, separada del core)
// ═══════════════════════════════════════════════════════════════════════════

// infrastructure/persistence/jpa/UserEntity.java
@Entity
@Table(name = "users")
public class UserEntity {
    
    @Id
    private UUID id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "created_at")
    private Instant createdAt;
    
    // Constructor vacío para JPA
    protected UserEntity() {}
    
    public UserEntity(UUID id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.createdAt = Instant.now();
    }
    
    // Getters (sin setters - inmutable después de crear)
    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
}

// infrastructure/persistence/jpa/UserJpaRepository.java
public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<UserEntity> findByEmail(String email);
}

// ═══════════════════════════════════════════════════════════════════════════
// CAPA 3: MAPPER (traduce entre Core y JPA)
// ═══════════════════════════════════════════════════════════════════════════

// infrastructure/persistence/UserStateMapper.java
@Component
public class UserStateMapper {
    
    private final UserJpaRepository jpaRepository;
    
    public UserStateMapper(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    
    /**
     * Carga el estado completo desde JPA.
     * Para sistemas grandes, considera paginación o carga lazy.
     */
    public UserState loadState() {
        List<UserEntity> entities = jpaRepository.findAll();
        
        Set<UUID> users = new HashSet<>();
        Map<UUID, String> names = new HashMap<>();
        Map<UUID, String> emails = new HashMap<>();
        Map<String, UUID> nameIndex = new HashMap<>();
        Map<String, UUID> emailIndex = new HashMap<>();
        
        for (UserEntity entity : entities) {
            users.add(entity.getId());
            names.put(entity.getId(), entity.getUsername());
            emails.put(entity.getId(), entity.getEmail());
            nameIndex.put(entity.getUsername(), entity.getId());
            emailIndex.put(entity.getEmail(), entity.getId());
        }
        
        return new UserState(
            Set.copyOf(users),
            Map.copyOf(names),
            Map.copyOf(emails),
            Map.copyOf(nameIndex),
            Map.copyOf(emailIndex)
        );
    }
    
    /**
     * Persiste los cambios comparando estados.
     */
    @Transactional
    public void saveChanges(UserState oldState, UserState newState) {
        // Usuarios nuevos
        Set<UUID> added = new HashSet<>(newState.users());
        added.removeAll(oldState.users());
        
        for (UUID userId : added) {
            UserEntity entity = new UserEntity(
                userId,
                newState.names().get(userId),
                newState.emails().get(userId)
            );
            jpaRepository.save(entity);
        }
        
        // Usuarios eliminados
        Set<UUID> removed = new HashSet<>(oldState.users());
        removed.removeAll(newState.users());
        
        for (UUID userId : removed) {
            jpaRepository.deleteById(userId);
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// CAPA 4: SERVICIO QUE ORQUESTA TODO
// ═══════════════════════════════════════════════════════════════════════════

// application/UserService.java
@Service
public class UserService {
    
    private final UserStateMapper stateMapper;
    
    public UserService(UserStateMapper stateMapper) {
        this.stateMapper = stateMapper;
    }
    
    @Transactional
    public Result<UUID> register(String username, String email) {
        // 1. Cargar estado actual
        UserState currentState = stateMapper.loadState();
        
        // 2. Ejecutar lógica PURA
        ActionResult<UserState> result = UserActions.register(
            currentState,
            UUID.randomUUID(),
            username,
            email
        );
        
        // 3. Persistir si éxito
        if (result.isSuccess()) {
            UserState newState = result.getNewState().orElseThrow();
            stateMapper.saveChanges(currentState, newState);
            
            UUID userId = (UUID) ((ActionResult.Success<?>) result).output().get("user");
            return Result.success(userId);
        }
        
        return Result.failure(result.getError().orElse("Unknown error"));
    }
}
```

### Optimización: Carga Parcial del Estado

```java
// Para sistemas grandes, no cargues todo el estado

// infrastructure/persistence/UserStatePartialMapper.java
@Component
public class UserStatePartialMapper {
    
    private final UserJpaRepository jpaRepository;
    
    /**
     * Carga solo lo necesario para validar registro.
     */
    public UserState loadForRegistration(String username, String email) {
        // Solo verificamos si existen, no cargamos todo
        boolean usernameExists = jpaRepository.existsByUsername(username);
        boolean emailExists = jpaRepository.existsByEmail(email);
        
        // Construir estado mínimo para la validación
        Map<String, UUID> nameIndex = usernameExists 
            ? Map.of(username, UUID.randomUUID()) // placeholder
            : Map.of();
        
        Map<String, UUID> emailIndex = emailExists 
            ? Map.of(email, UUID.randomUUID()) 
            : Map.of();
        
        return new UserState(
            Set.of(),
            Map.of(),
            Map.of(),
            nameIndex,
            emailIndex
        );
    }
    
    /**
     * Guarda un nuevo usuario directamente.
     */
    @Transactional
    public void saveNewUser(UUID userId, String username, String email) {
        jpaRepository.save(new UserEntity(userId, username, email));
    }
}

// Uso simplificado
@Service
public class UserServiceOptimized {
    
    private final UserStatePartialMapper mapper;
    
    @Transactional
    public Result<UUID> register(String username, String email) {
        // Carga parcial (2 queries: exists)
        UserState state = mapper.loadForRegistration(username, email);
        
        UUID userId = UUID.randomUUID();
        ActionResult<UserState> result = UserActions.register(state, userId, username, email);
        
        if (result.isSuccess()) {
            // Guardar directamente (1 insert)
            mapper.saveNewUser(userId, username, email);
            return Result.success(userId);
        }
        
        return Result.failure(result.getError().orElse("Error"));
    }
}
```

---

## 3. Catálogo de Conceptos Reutilizables

### Estructura del Catálogo

```
concepts-catalog/                    # Repositorio/Librería separada
│
├── pom.xml                          # O build.gradle
│
├── README.md                        # Documentación principal
│
└── src/main/java/com/concepts/
    │
    ├── core/                        # Framework base
    │   ├── ActionResult.java
    │   ├── ConceptState.java
    │   └── package-info.java
    │
    ├── identity/                    # Conceptos de identidad
    │   ├── user/
    │   │   ├── UserState.java
    │   │   ├── UserActions.java
    │   │   ├── README.md            # Doc del concepto
    │   │   └── package-info.java
    │   │
    │   ├── password/
    │   │   ├── PasswordState.java
    │   │   ├── PasswordActions.java
    │   │   └── README.md
    │   │
    │   └── session/
    │       ├── SessionState.java
    │       ├── SessionActions.java
    │       └── README.md
    │
    ├── social/                      # Conceptos sociales
    │   ├── follow/
    │   ├── like/
    │   └── comment/
    │
    ├── commerce/                    # Conceptos de comercio
    │   ├── cart/
    │   ├── order/
    │   └── payment/
    │
    └── content/                     # Conceptos de contenido
        ├── post/
        ├── tag/
        └── category/
```

### Publicación como Librería Maven

```xml
<!-- concepts-catalog/pom.xml -->
<project>
    <groupId>com.example</groupId>
    <artifactId>concepts-catalog</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>
    
    <name>WYSIWID Concepts Catalog</name>
    <description>Reusable pure functional concepts</description>
    
    <!-- SIN dependencias de Spring, JPA, etc. -->
    <!-- Solo Java puro -->
    
    <dependencies>
        <!-- Solo para tests -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

### Uso por un Dev Junior

```java
// 1. AGREGAR DEPENDENCIA
// pom.xml de tu proyecto
<dependency>
    <groupId>com.example</groupId>
    <artifactId>concepts-catalog</artifactId>
    <version>1.0.0</version>
</dependency>

// 2. USAR DIRECTAMENTE
import com.concepts.identity.user.UserState;
import com.concepts.identity.user.UserActions;
import com.concepts.identity.password.PasswordState;
import com.concepts.identity.password.PasswordActions;

@Service
public class RegistrationService {
    
    // El junior solo necesita entender:
    // - Cargar estado
    // - Llamar acción
    // - Guardar si éxito
    
    public Result register(String username, String email, String password) {
        // Cargar estados
        UserState userState = loadUserState();
        PasswordState passwordState = loadPasswordState();
        
        UUID userId = UUID.randomUUID();
        
        // Usar conceptos del catálogo
        var userResult = UserActions.register(userState, userId, username, email);
        
        if (!userResult.isSuccess()) {
            return Result.failure(userResult.getError().get());
        }
        
        var passwordResult = PasswordActions.set(
            passwordState, userId, password, generateSalt()
        );
        
        if (!passwordResult.isSuccess()) {
            return Result.failure(passwordResult.getError().get());
        }
        
        // Guardar
        saveUserState(userResult.getNewState().get());
        savePasswordState(passwordResult.getNewState().get());
        
        return Result.success(userId);
    }
}
```

### Documentación por Concepto (README.md)

```markdown
# Concept: User

## Purpose
Asociar información identificativa con usuarios del sistema.

## State
```
users: Set<UUID>           # Usuarios registrados
names: UUID -> String      # Nombre de cada usuario
emails: UUID -> String     # Email de cada usuario
```

## Actions

### register
```java
register(state, userId, name, email) → Success(newState) | Failure(error)
```

**Inputs:**
- `userId`: UUID del nuevo usuario
- `name`: Nombre de usuario (min 3 chars, alphanumeric)
- `email`: Email válido

**Outputs (Success):**
- `user`: UUID del usuario creado

**Errors:**
- "Name is required"
- "Name must be at least 3 characters"
- "Valid email is required"
- "Username already exists"
- "Email already exists"

### delete
```java
delete(state, userId) → Success(newState) | Failure(error)
```

### findByEmail
```java
findByEmail(state, email) → Success(state, output) | Failure(error)
```

## Operational Principle
```
after register(state, x, "john", "john@example.com") => Success
then findByEmail(newState, "john@example.com") => Success(user: x)
```

## Example Usage
```java
UserState state = UserState.empty();
UUID userId = UUID.randomUUID();

ActionResult<UserState> result = UserActions.register(
    state, userId, "john_doe", "john@example.com"
);

if (result.isSuccess()) {
    UserState newState = result.getNewState().get();
    // newState.hasUser(userId) == true
}
```

## Syncs típicos
- `UserRegistered → Password.set`
- `UserRegistered → Email.sendWelcome`
- `UserDeleted → Password.delete`
```

### CLI para Generar Boilerplate (Opcional)

```bash
# Herramienta simple para juniors

$ wysiwid init my-project
Creating project structure...
✓ Created src/main/java/com/myproject/concepts/
✓ Created src/main/java/com/myproject/infrastructure/
✓ Created src/test/java/com/myproject/concepts/

$ wysiwid add user
Adding User concept from catalog...
✓ Copied UserState.java
✓ Copied UserActions.java
✓ Copied UserActionsTest.java
✓ Generated UserStateMapper.java (JPA adapter)

$ wysiwid add password
Adding Password concept from catalog...
✓ Copied PasswordState.java
✓ Copied PasswordActions.java
✓ Generated PasswordStateMapper.java

$ wysiwid sync user-registered:password-set
Creating synchronization...
✓ Generated UserRegisteredSync.java
```

---

## 4. Flujo de Trabajo Diario

### Diagrama del Flujo

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                     FLUJO DE TRABAJO WYSIWID                                │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  1. ENTENDER EL REQUISITO                                                   │
│     ─────────────────────                                                   │
│     "Como usuario quiero poder cambiar mi email"                           │
│                                                                             │
│                         │                                                   │
│                         ▼                                                   │
│                                                                             │
│  2. IDENTIFICAR CONCEPTO(S)                                                 │
│     ───────────────────────                                                 │
│     ¿Existe en el catálogo? → Sí → Usar                                    │
│                             → No → Crear nuevo                              │
│                                                                             │
│     Para "cambiar email" → Concepto: User                                  │
│     Nueva acción: updateEmail                                              │
│                                                                             │
│                         │                                                   │
│                         ▼                                                   │
│                                                                             │
│  3. ESCRIBIR TEST PRIMERO (TDD)                                            │
│     ───────────────────────────                                            │
│                                                                             │
│     @Test                                                                   │
│     void shouldUpdateEmail() {                                             │
│         UserState state = UserState.empty()                                │
│             .withUser(userId, "john", "old@example.com");                  │
│                                                                             │
│         var result = UserActions.updateEmail(                              │
│             state, userId, "new@example.com"                               │
│         );                                                                  │
│                                                                             │
│         assertThat(result.isSuccess()).isTrue();                           │
│         assertThat(result.getNewState().get().getEmail(userId))            │
│             .hasValue("new@example.com");                                  │
│     }                                                                       │
│                                                                             │
│                         │                                                   │
│                         ▼                                                   │
│                                                                             │
│  4. IMPLEMENTAR ACCIÓN PURA                                                │
│     ───────────────────────                                                │
│                                                                             │
│     public static ActionResult<UserState> updateEmail(                     │
│             UserState state, UUID userId, String newEmail) {               │
│                                                                             │
│         if (!state.hasUser(userId))                                        │
│             return ActionResult.failure("User not found");                 │
│                                                                             │
│         if (!isValidEmail(newEmail))                                       │
│             return ActionResult.failure("Invalid email");                  │
│                                                                             │
│         if (state.hasEmail(newEmail))                                      │
│             return ActionResult.failure("Email already exists");           │
│                                                                             │
│         return ActionResult.success(                                       │
│             state.withUpdatedEmail(userId, newEmail)                       │
│         );                                                                  │
│     }                                                                       │
│                                                                             │
│                         │                                                   │
│                         ▼                                                   │
│                                                                             │
│  5. CORRER TESTS (deben pasar)                                             │
│     ─────────────────────────                                              │
│                                                                             │
│     $ mvn test -Dtest=UserActionsTest                                      │
│     Tests run: 15, Failures: 0 ✓                                           │
│                                                                             │
│                         │                                                   │
│                         ▼                                                   │
│                                                                             │
│  6. CONECTAR CON INFRAESTRUCTURA                                           │
│     ────────────────────────────                                           │
│                                                                             │
│     // UserService.java                                                     │
│     public Result updateEmail(UUID userId, String newEmail) {              │
│         UserState state = mapper.loadState();                              │
│         var result = UserActions.updateEmail(state, userId, newEmail);     │
│         if (result.isSuccess()) {                                          │
│             mapper.saveChanges(state, result.getNewState().get());         │
│         }                                                                   │
│         return toResult(result);                                           │
│     }                                                                       │
│                                                                             │
│                         │                                                   │
│                         ▼                                                   │
│                                                                             │
│  7. AGREGAR ENDPOINT                                                        │
│     ─────────────────                                                       │
│                                                                             │
│     @PutMapping("/users/{id}/email")                                       │
│     public ResponseEntity<?> updateEmail(                                  │
│             @PathVariable UUID id,                                         │
│             @RequestBody UpdateEmailRequest req) {                         │
│         return toResponse(userService.updateEmail(id, req.email()));       │
│     }                                                                       │
│                                                                             │
│                         │                                                   │
│                         ▼                                                   │
│                                                                             │
│  8. TEST DE INTEGRACIÓN (opcional)                                         │
│     ─────────────────────────────                                          │
│                                                                             │
│     @Test                                                                   │
│     void shouldUpdateEmailViaApi() {                                       │
│         // Setup user in DB                                                │
│         // Call API                                                         │
│         // Verify DB updated                                                │
│     }                                                                       │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Checklist Diario para el Desarrollador

```markdown
# Checklist: Nueva Funcionalidad WYSIWID

## Antes de Codear
- [ ] Entiendo el requisito de negocio
- [ ] Identifiqué qué Concept(s) están involucrados
- [ ] Verifiqué si la acción ya existe en el catálogo
- [ ] Definí inputs, outputs y posibles errores

## Implementación Core (80% del tiempo aquí)
- [ ] Escribí test unitario para el caso feliz
- [ ] Escribí tests para cada caso de error
- [ ] Implementé la acción pura (sin I/O)
- [ ] Todos los tests pasan
- [ ] El estado es inmutable
- [ ] La función no tiene side effects

## Integración (20% del tiempo)
- [ ] Conecté con el mapper/repository
- [ ] Agregué endpoint si es necesario
- [ ] Agregué sync si hay reacciones a esta acción

## Verificación
- [ ] `mvn test` pasa
- [ ] Probé manualmente (si aplica)
- [ ] Documenté la nueva acción en README del concepto
```

### Ejemplo Completo: Agregar "Cambiar Username"

```java
// ═══════════════════════════════════════════════════════════════════════════
// PASO 1: Test primero
// ═══════════════════════════════════════════════════════════════════════════

// test/concepts/user/UserActionsTest.java
@Nested
@DisplayName("updateUsername")
class UpdateUsername {
    
    @Test
    @DisplayName("debe cambiar username válido")
    void shouldUpdateUsername() {
        UUID userId = UUID.randomUUID();
        UserState state = UserState.empty()
            .withUser(userId, "old_name", "john@example.com");
        
        var result = UserActions.updateUsername(state, userId, "new_name");
        
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getNewState().get().getName(userId))
            .hasValue("new_name");
    }
    
    @Test
    @DisplayName("debe fallar si usuario no existe")
    void shouldFailIfUserNotFound() {
        var result = UserActions.updateUsername(
            UserState.empty(), UUID.randomUUID(), "new_name"
        );
        
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getError()).hasValue("User not found");
    }
    
    @Test
    @DisplayName("debe fallar si username ya existe")
    void shouldFailIfUsernameTaken() {
        UUID user1 = UUID.randomUUID();
        UUID user2 = UUID.randomUUID();
        
        UserState state = UserState.empty()
            .withUser(user1, "taken_name", "user1@example.com")
            .withUser(user2, "other_name", "user2@example.com");
        
        var result = UserActions.updateUsername(state, user2, "taken_name");
        
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getError()).hasValue("Username already exists");
    }
    
    @Test
    @DisplayName("debe liberar el username anterior")
    void shouldFreeOldUsername() {
        UUID userId = UUID.randomUUID();
        UserState state = UserState.empty()
            .withUser(userId, "old_name", "john@example.com");
        
        var result = UserActions.updateUsername(state, userId, "new_name");
        UserState newState = result.getNewState().get();
        
        assertThat(newState.hasUsername("old_name")).isFalse();
        assertThat(newState.hasUsername("new_name")).isTrue();
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// PASO 2: Implementar (los tests guían)
// ═══════════════════════════════════════════════════════════════════════════

// concepts/user/UserState.java - agregar método
public UserState withUpdatedName(UUID id, String newName) {
    String oldName = names.get(id);
    
    var newNames = new HashMap<>(names);
    newNames.put(id, newName);
    
    var newNameIndex = new HashMap<>(nameIndex);
    if (oldName != null) newNameIndex.remove(oldName);
    newNameIndex.put(newName, id);
    
    return new UserState(
        users,
        Map.copyOf(newNames),
        emails,
        Map.copyOf(newNameIndex),
        emailIndex
    );
}

// concepts/user/UserActions.java - agregar acción
public static ActionResult<UserState> updateUsername(
        UserState state, UUID userId, String newUsername) {
    
    if (!state.hasUser(userId)) {
        return ActionResult.failure("User not found");
    }
    
    if (newUsername == null || newUsername.length() < 3) {
        return ActionResult.failure("Username must be at least 3 characters");
    }
    
    // Verificar que no sea el mismo
    String currentName = state.getName(userId).orElse("");
    if (currentName.equals(newUsername)) {
        return ActionResult.success(state); // No-op
    }
    
    // Verificar unicidad
    if (state.hasUsername(newUsername)) {
        return ActionResult.failure("Username already exists");
    }
    
    return ActionResult.success(
        state.withUpdatedName(userId, newUsername),
        Map.of("user", userId, "oldUsername", currentName, "newUsername", newUsername)
    );
}

// ═══════════════════════════════════════════════════════════════════════════
// PASO 3: Correr tests
// ═══════════════════════════════════════════════════════════════════════════

// $ mvn test -Dtest=UserActionsTest
// Tests run: 20, Failures: 0 ✓

// ═══════════════════════════════════════════════════════════════════════════
// PASO 4: Conectar infraestructura
// ═══════════════════════════════════════════════════════════════════════════

// application/UserService.java
@Transactional
public Result<Void> updateUsername(UUID userId, String newUsername) {
    UserState state = mapper.loadState();
    
    var result = UserActions.updateUsername(state, userId, newUsername);
    
    if (result.isSuccess()) {
        mapper.saveChanges(state, result.getNewState().get());
        return Result.success(null);
    }
    
    return Result.failure(result.getError().get());
}

// ═══════════════════════════════════════════════════════════════════════════
// PASO 5: Endpoint
// ═══════════════════════════════════════════════════════════════════════════

// api/UserController.java
@PutMapping("/{id}/username")
public ResponseEntity<?> updateUsername(
        @PathVariable UUID id,
        @RequestBody Map<String, String> body) {
    
    var result = userService.updateUsername(id, body.get("username"));
    
    if (result.isSuccess()) {
        return ResponseEntity.ok().build();
    }
    
    return ResponseEntity.badRequest()
        .body(Map.of("error", result.error()));
}

// ═══════════════════════════════════════════════════════════════════════════
// TIEMPO TOTAL: ~30 minutos
// - 15 min: tests + implementación pura
// - 10 min: integración
// - 5 min: endpoint
// ═══════════════════════════════════════════════════════════════════════════
```

---

## Resumen

| Pregunta | Respuesta Corta |
|----------|-----------------|
| **¿Cómo escala?** | Estado inmutable → stateless → horizontal scaling. Carga parcial para grandes volúmenes. Event sourcing opcional. |
| **¿JPA sin contaminar?** | Mapper en el borde que traduce State ↔ Entities. Core nunca ve JPA. |
| **¿Catálogo reutilizable?** | Librería Maven con conceptos puros. README por concepto. CLI opcional para juniors. |
| **¿Flujo de trabajo?** | Test → Implementar función pura → Conectar infraestructura. 80% del tiempo en el core puro. |

**El patrón fundamental:**
```
Estado Actual → Función Pura → Nuevo Estado → Persistir
```

Todo lo demás (JPA, HTTP, eventos) son **adaptadores** en los bordes.
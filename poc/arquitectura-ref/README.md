Tienes toda la razón. Voy a refactorizar para usar una arquitectura hexagonal real con puertos y adaptadores.

## Nueva Estructura del Proyecto

```
src/
├── main/java/com/example/
│   │
│   ├── shared/
│   │   ├── domain/
│   │   │   ├── Concept.java
│   │   │   ├── Action.java
│   │   │   └── ActionResult.java
│   │   └── application/
│   │       ├── Synchronization.java
│   │       ├── SyncEngine.java
│   │       └── ActionCompletion.java
│   │
│   └── features/
│       └── registration/
│           ├── docs/
│           │   └── USER_STORY.md
│           │
│           ├── domain/                    # NÚCLEO PURO (sin dependencias externas)
│           │   ├── model/
│           │   │   ├── User.java
│           │   │   ├── UserId.java
│           │   │   ├── Email.java
│           │   │   ├── Username.java
│           │   │   ├── Password.java
│           │   │   └── HashedPassword.java
│           │   ├── ports/                 # INTERFACES (Puertos)
│           │   │   ├── UserRepository.java
│           │   │   ├── PasswordRepository.java
│           │   │   └── EmailService.java
│           │   └── services/              # Lógica de dominio
│           │       └── PasswordHasher.java
│           │
│           ├── application/               # CASOS DE USO (Concepts + Syncs)
│           │   ├── concepts/
│           │   │   ├── UserConcept.java
│           │   │   └── PasswordConcept.java
│           │   └── syncs/
│           │       ├── RegistrationPasswordSync.java
│           │       └── CompensateFailedRegistrationSync.java
│           │
│           └── infrastructure/            # ADAPTADORES (Implementaciones reales)
│               ├── persistence/
│               │   ├── jpa/
│               │   │   ├── JpaUserRepository.java
│               │   │   ├── JpaPasswordRepository.java
│               │   │   └── entities/
│               │   │       ├── UserJpaEntity.java
│               │   │       └── PasswordJpaEntity.java
│               │   └── inmemory/
│               │       ├── InMemoryUserRepository.java
│               │       └── InMemoryPasswordRepository.java
│               └── services/
│                   ├── SmtpEmailService.java
│                   └── FakeEmailService.java
│
└── test/java/com/example/
    └── features/
        └── registration/
            ├── domain/                    # Tests del DOMINIO PURO
            │   ├── model/
            │   │   ├── EmailTest.java
            │   │   ├── UsernameTest.java
            │   │   └── PasswordTest.java
            │   └── services/
            │       └── PasswordHasherTest.java
            │
            ├── application/               # Tests con FAKES/MOCKS
            │   └── concepts/
            │       ├── UserConceptTest.java
            │       └── PasswordConceptTest.java
            │
            └── acceptance/                # Tests E2E del slice
                └── RegistrationAcceptanceTest.java
```

---

## 1. Domain Layer - Modelos (Value Objects y Entities)

### `domain/model/UserId.java`

```java
package com.example.features.registration.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object que representa el identificador único de un usuario.
 */
public record UserId(UUID value) {
    
    public UserId {
        Objects.requireNonNull(value, "UserId cannot be null");
    }
    
    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }
    
    public static UserId from(String value) {
        return new UserId(UUID.fromString(value));
    }
    
    @Override
    public String toString() {
        return value.toString();
    }
}
```

### `domain/model/Email.java`

```java
package com.example.features.registration.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object que representa un email válido.
 * Encapsula las reglas de validación del dominio.
 */
public record Email(String value) {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    public Email {
        Objects.requireNonNull(value, "Email cannot be null");
        if (!isValid(value)) {
            throw new IllegalArgumentException("Invalid email format: " + value);
        }
    }
    
    public static boolean isValid(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
    
    public static Email of(String value) {
        return new Email(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
```

### `domain/model/Username.java`

```java
package com.example.features.registration.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object que representa un nombre de usuario válido.
 */
public record Username(String value) {
    
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 50;
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]+$");
    
    public Username {
        Objects.requireNonNull(value, "Username cannot be null");
        validate(value);
    }
    
    private static void validate(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        if (value.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                "Username must be at least " + MIN_LENGTH + " characters"
            );
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                "Username cannot exceed " + MAX_LENGTH + " characters"
            );
        }
        if (!USERNAME_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                "Username can only contain letters, numbers, and underscores"
            );
        }
    }
    
    public static Username of(String value) {
        return new Username(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
```

### `domain/model/Password.java`

```java
package com.example.features.registration.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Value Object que representa una contraseña en texto plano (antes de hashear).
 * Encapsula las reglas de validación de seguridad.
 */
public record Password(String value) {
    
    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 128;
    
    public Password {
        Objects.requireNonNull(value, "Password cannot be null");
    }
    
    /**
     * Valida la contraseña y retorna lista de errores (vacía si es válida).
     */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        
        if (value.length() < MIN_LENGTH) {
            errors.add("Password must be at least " + MIN_LENGTH + " characters");
        }
        if (value.length() > MAX_LENGTH) {
            errors.add("Password cannot exceed " + MAX_LENGTH + " characters");
        }
        if (!value.chars().anyMatch(Character::isUpperCase)) {
            errors.add("Password must contain at least one uppercase letter");
        }
        if (!value.chars().anyMatch(Character::isLowerCase)) {
            errors.add("Password must contain at least one lowercase letter");
        }
        if (!value.chars().anyMatch(Character::isDigit)) {
            errors.add("Password must contain at least one digit");
        }
        
        return errors;
    }
    
    public boolean isValid() {
        return validate().isEmpty();
    }
    
    public static Password of(String value) {
        return new Password(value);
    }
    
    @Override
    public String toString() {
        return "********"; // Nunca exponer el password en logs
    }
}
```

### `domain/model/HashedPassword.java`

```java
package com.example.features.registration.domain.model;

import java.util.Objects;

/**
 * Value Object que representa una contraseña hasheada.
 */
public record HashedPassword(String hash, String salt) {
    
    public HashedPassword {
        Objects.requireNonNull(hash, "Hash cannot be null");
        Objects.requireNonNull(salt, "Salt cannot be null");
    }
    
    @Override
    public String toString() {
        return "HashedPassword[****]"; // No exponer hash
    }
}
```

### `domain/model/User.java`

```java
package com.example.features.registration.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity que representa un usuario del sistema.
 * Aggregate Root del bounded context de Registration.
 */
public class User {
    
    private final UserId id;
    private Username username;
    private Email email;
    private final Instant createdAt;
    private Instant updatedAt;
    
    private User(UserId id, Username username, Email email, Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.username = Objects.requireNonNull(username);
        this.email = Objects.requireNonNull(email);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = createdAt;
    }
    
    public static User create(UserId id, Username username, Email email) {
        return new User(id, username, email, Instant.now());
    }
    
    // Para reconstruir desde persistencia
    public static User reconstitute(
            UserId id, 
            Username username, 
            Email email, 
            Instant createdAt, 
            Instant updatedAt) {
        User user = new User(id, username, email, createdAt);
        user.updatedAt = updatedAt;
        return user;
    }
    
    public void changeUsername(Username newUsername) {
        this.username = Objects.requireNonNull(newUsername);
        this.updatedAt = Instant.now();
    }
    
    public void changeEmail(Email newEmail) {
        this.email = Objects.requireNonNull(newEmail);
        this.updatedAt = Instant.now();
    }
    
    // Getters
    public UserId getId() { return id; }
    public Username getUsername() { return username; }
    public Email getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
```

---

## 2. Domain Layer - Puertos (Interfaces)

### `domain/ports/UserRepository.java`

```java
package com.example.features.registration.domain.ports;

import com.example.features.registration.domain.model.Email;
import com.example.features.registration.domain.model.User;
import com.example.features.registration.domain.model.UserId;
import com.example.features.registration.domain.model.Username;

import java.util.Optional;

/**
 * Puerto de salida para persistencia de usuarios.
 * El dominio define QUÉ necesita, la infraestructura define CÓMO.
 */
public interface UserRepository {
    
    /**
     * Guarda un usuario (crea o actualiza).
     */
    void save(User user);
    
    /**
     * Busca un usuario por ID.
     */
    Optional<User> findById(UserId id);
    
    /**
     * Busca un usuario por username.
     */
    Optional<User> findByUsername(Username username);
    
    /**
     * Busca un usuario por email.
     */
    Optional<User> findByEmail(Email email);
    
    /**
     * Verifica si existe un usuario con el username dado.
     */
    boolean existsByUsername(Username username);
    
    /**
     * Verifica si existe un usuario con el email dado.
     */
    boolean existsByEmail(Email email);
    
    /**
     * Elimina un usuario.
     */
    void delete(UserId id);
    
    /**
     * Cuenta el total de usuarios.
     */
    long count();
}
```

### `domain/ports/PasswordRepository.java`

```java
package com.example.features.registration.domain.ports;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.UserId;

import java.util.Optional;

/**
 * Puerto de salida para persistencia de contraseñas.
 */
public interface PasswordRepository {
    
    /**
     * Guarda la contraseña hasheada de un usuario.
     */
    void save(UserId userId, HashedPassword password);
    
    /**
     * Obtiene la contraseña hasheada de un usuario.
     */
    Optional<HashedPassword> findByUserId(UserId userId);
    
    /**
     * Elimina la contraseña de un usuario.
     */
    void delete(UserId userId);
    
    /**
     * Verifica si existe contraseña para el usuario.
     */
    boolean existsByUserId(UserId userId);
}
```

### `domain/ports/EmailService.java`

```java
package com.example.features.registration.domain.ports;

import com.example.features.registration.domain.model.Email;

/**
 * Puerto de salida para envío de correos electrónicos.
 */
public interface EmailService {
    
    /**
     * Envía un correo de bienvenida al nuevo usuario.
     */
    void sendWelcomeEmail(Email to, String username);
    
    /**
     * Envía un correo de verificación de cuenta.
     */
    void sendVerificationEmail(Email to, String verificationToken);
    
    /**
     * Envía un correo de restablecimiento de contraseña.
     */
    void sendPasswordResetEmail(Email to, String resetToken);
}
```

---

## 3. Domain Layer - Servicios de Dominio

### `domain/services/PasswordHasher.java`

```java
package com.example.features.registration.domain.services;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.Password;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Servicio de dominio para hashear contraseñas.
 * 
 * Nota: En producción usar BCrypt, Argon2 o similar.
 * Esta implementación es simplificada para el ejemplo.
 */
public class PasswordHasher {
    
    private static final int SALT_LENGTH = 16;
    private final SecureRandom secureRandom;
    
    public PasswordHasher() {
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Hashea una contraseña generando un salt aleatorio.
     */
    public HashedPassword hash(Password password) {
        String salt = generateSalt();
        String hash = computeHash(password.value(), salt);
        return new HashedPassword(hash, salt);
    }
    
    /**
     * Verifica si una contraseña coincide con el hash almacenado.
     */
    public boolean verify(Password password, HashedPassword storedPassword) {
        String computedHash = computeHash(password.value(), storedPassword.salt());
        return constantTimeEquals(computedHash, storedPassword.hash());
    }
    
    private String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    private String computeHash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String toHash = password + salt;
            byte[] hash = md.digest(toHash.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
    
    /**
     * Comparación en tiempo constante para prevenir timing attacks.
     */
    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
```

---

## 4. Infrastructure Layer - Adaptadores de Persistencia

### `infrastructure/persistence/inmemory/InMemoryUserRepository.java`

```java
package com.example.features.registration.infrastructure.persistence.inmemory;

import com.example.features.registration.domain.model.Email;
import com.example.features.registration.domain.model.User;
import com.example.features.registration.domain.model.UserId;
import com.example.features.registration.domain.model.Username;
import com.example.features.registration.domain.ports.UserRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria para tests y desarrollo.
 */
public class InMemoryUserRepository implements UserRepository {
    
    private final Map<UserId, User> usersById = new ConcurrentHashMap<>();
    private final Map<Username, UserId> usersByUsername = new ConcurrentHashMap<>();
    private final Map<Email, UserId> usersByEmail = new ConcurrentHashMap<>();
    
    @Override
    public void save(User user) {
        // Limpiar índices antiguos si es una actualización
        User existing = usersById.get(user.getId());
        if (existing != null) {
            usersByUsername.remove(existing.getUsername());
            usersByEmail.remove(existing.getEmail());
        }
        
        // Guardar y actualizar índices
        usersById.put(user.getId(), user);
        usersByUsername.put(user.getUsername(), user.getId());
        usersByEmail.put(user.getEmail(), user.getId());
    }
    
    @Override
    public Optional<User> findById(UserId id) {
        return Optional.ofNullable(usersById.get(id));
    }
    
    @Override
    public Optional<User> findByUsername(Username username) {
        return Optional.ofNullable(usersByUsername.get(username))
            .flatMap(this::findById);
    }
    
    @Override
    public Optional<User> findByEmail(Email email) {
        return Optional.ofNullable(usersByEmail.get(email))
            .flatMap(this::findById);
    }
    
    @Override
    public boolean existsByUsername(Username username) {
        return usersByUsername.containsKey(username);
    }
    
    @Override
    public boolean existsByEmail(Email email) {
        return usersByEmail.containsKey(email);
    }
    
    @Override
    public void delete(UserId id) {
        User user = usersById.remove(id);
        if (user != null) {
            usersByUsername.remove(user.getUsername());
            usersByEmail.remove(user.getEmail());
        }
    }
    
    @Override
    public long count() {
        return usersById.size();
    }
    
    // Método para tests: limpiar todo
    public void clear() {
        usersById.clear();
        usersByUsername.clear();
        usersByEmail.clear();
    }
}
```

### `infrastructure/persistence/inmemory/InMemoryPasswordRepository.java`

```java
package com.example.features.registration.infrastructure.persistence.inmemory;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.UserId;
import com.example.features.registration.domain.ports.PasswordRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria para tests y desarrollo.
 */
public class InMemoryPasswordRepository implements PasswordRepository {
    
    private final Map<UserId, HashedPassword> passwords = new ConcurrentHashMap<>();
    
    @Override
    public void save(UserId userId, HashedPassword password) {
        passwords.put(userId, password);
    }
    
    @Override
    public Optional<HashedPassword> findByUserId(UserId userId) {
        return Optional.ofNullable(passwords.get(userId));
    }
    
    @Override
    public void delete(UserId userId) {
        passwords.remove(userId);
    }
    
    @Override
    public boolean existsByUserId(UserId userId) {
        return passwords.containsKey(userId);
    }
    
    public void clear() {
        passwords.clear();
    }
}
```

### `infrastructure/persistence/jpa/entities/UserJpaEntity.java`

```java
package com.example.features.registration.infrastructure.persistence.jpa.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidad JPA para persistir usuarios en base de datos relacional.
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_users_username", columnList = "username", unique = true),
    @Index(name = "idx_users_email", columnList = "email", unique = true)
})
public class UserJpaEntity {
    
    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String username;
    
    @Column(nullable = false, unique = true, length = 255)
    private String email;
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    protected UserJpaEntity() {} // JPA
    
    public UserJpaEntity(UUID id, String username, String email, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters y setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
```

### `infrastructure/persistence/jpa/JpaUserRepository.java`

```java
package com.example.features.registration.infrastructure.persistence.jpa;

import com.example.features.registration.domain.model.*;
import com.example.features.registration.domain.ports.UserRepository;
import com.example.features.registration.infrastructure.persistence.jpa.entities.UserJpaEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementación JPA del repositorio de usuarios.
 * Usa Spring Data JPA y transacciones.
 */
@Repository
@Transactional
public class JpaUserRepository implements UserRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public void save(User user) {
        UserJpaEntity entity = toEntity(user);
        entityManager.merge(entity);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(UserId id) {
        UserJpaEntity entity = entityManager.find(UserJpaEntity.class, id.value());
        return Optional.ofNullable(entity).map(this::toDomain);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(Username username) {
        try {
            UserJpaEntity entity = entityManager
                .createQuery("SELECT u FROM UserJpaEntity u WHERE u.username = :username", UserJpaEntity.class)
                .setParameter("username", username.value())
                .getSingleResult();
            return Optional.of(toDomain(entity));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(Email email) {
        try {
            UserJpaEntity entity = entityManager
                .createQuery("SELECT u FROM UserJpaEntity u WHERE u.email = :email", UserJpaEntity.class)
                .setParameter("email", email.value())
                .getSingleResult();
            return Optional.of(toDomain(entity));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(Username username) {
        Long count = entityManager
            .createQuery("SELECT COUNT(u) FROM UserJpaEntity u WHERE u.username = :username", Long.class)
            .setParameter("username", username.value())
            .getSingleResult();
        return count > 0;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(Email email) {
        Long count = entityManager
            .createQuery("SELECT COUNT(u) FROM UserJpaEntity u WHERE u.email = :email", Long.class)
            .setParameter("email", email.value())
            .getSingleResult();
        return count > 0;
    }
    
    @Override
    public void delete(UserId id) {
        UserJpaEntity entity = entityManager.find(UserJpaEntity.class, id.value());
        if (entity != null) {
            entityManager.remove(entity);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public long count() {
        return entityManager
            .createQuery("SELECT COUNT(u) FROM UserJpaEntity u", Long.class)
            .getSingleResult();
    }
    
    private UserJpaEntity toEntity(User user) {
        return new UserJpaEntity(
            user.getId().value(),
            user.getUsername().value(),
            user.getEmail().value(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
    
    private User toDomain(UserJpaEntity entity) {
        return User.reconstitute(
            new UserId(entity.getId()),
            Username.of(entity.getUsername()),
            Email.of(entity.getEmail()),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
```

---

## 5. Infrastructure Layer - Servicios Externos

### `infrastructure/services/FakeEmailService.java`

```java
package com.example.features.registration.infrastructure.services;

import com.example.features.registration.domain.model.Email;
import com.example.features.registration.domain.ports.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación fake para tests.
 * Registra los emails "enviados" para verificación en tests.
 */
public class FakeEmailService implements EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(FakeEmailService.class);
    
    public record SentEmail(String type, Email to, String content) {}
    
    private final List<SentEmail> sentEmails = new ArrayList<>();
    
    @Override
    public void sendWelcomeEmail(Email to, String username) {
        SentEmail email = new SentEmail("WELCOME", to, "Welcome " + username);
        sentEmails.add(email);
        logger.debug("Fake email sent: WELCOME to {}", to);
    }
    
    @Override
    public void sendVerificationEmail(Email to, String verificationToken) {
        SentEmail email = new SentEmail("VERIFICATION", to, "Token: " + verificationToken);
        sentEmails.add(email);
        logger.debug("Fake email sent: VERIFICATION to {}", to);
    }
    
    @Override
    public void sendPasswordResetEmail(Email to, String resetToken) {
        SentEmail email = new SentEmail("PASSWORD_RESET", to, "Reset token: " + resetToken);
        sentEmails.add(email);
        logger.debug("Fake email sent: PASSWORD_RESET to {}", to);
    }
    
    // Métodos para verificación en tests
    
    public List<SentEmail> getSentEmails() {
        return List.copyOf(sentEmails);
    }
    
    public boolean wasEmailSent(String type, Email to) {
        return sentEmails.stream()
            .anyMatch(e -> e.type().equals(type) && e.to().equals(to));
    }
    
    public void clear() {
        sentEmails.clear();
    }
}
```

### `infrastructure/services/SmtpEmailService.java`

```java
package com.example.features.registration.infrastructure.services;

import com.example.features.registration.domain.model.Email;
import com.example.features.registration.domain.ports.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Implementación real usando SMTP.
 */
@Service
public class SmtpEmailService implements EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(SmtpEmailService.class);
    
    private final JavaMailSender mailSender;
    private final String fromAddress;
    
    public SmtpEmailService(JavaMailSender mailSender, String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }
    
    @Override
    public void sendWelcomeEmail(Email to, String username) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to.value());
        message.setSubject("Welcome to Our Platform!");
        message.setText("Hello " + username + ",\n\nWelcome to our platform!");
        
        try {
            mailSender.send(message);
            logger.info("Welcome email sent to {}", to);
        } catch (Exception e) {
            logger.error("Failed to send welcome email to {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    @Override
    public void sendVerificationEmail(Email to, String verificationToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to.value());
        message.setSubject("Verify Your Email");
        message.setText("Click here to verify: https://example.com/verify?token=" + verificationToken);
        
        try {
            mailSender.send(message);
            logger.info("Verification email sent to {}", to);
        } catch (Exception e) {
            logger.error("Failed to send verification email to {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    @Override
    public void sendPasswordResetEmail(Email to, String resetToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to.value());
        message.setSubject("Password Reset Request");
        message.setText("Click here to reset: https://example.com/reset?token=" + resetToken);
        
        try {
            mailSender.send(message);
            logger.info("Password reset email sent to {}", to);
        } catch (Exception e) {
            logger.error("Failed to send password reset email to {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
```

---

## 6. Application Layer - Concepts (Casos de Uso)

### `application/concepts/UserConcept.java`

```java
package com.example.features.registration.application.concepts;

import com.example.features.registration.domain.model.*;
import com.example.features.registration.domain.ports.EmailService;
import com.example.features.registration.domain.ports.UserRepository;
import com.example.shared.domain.ActionResult;
import com.example.shared.domain.Concept;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;

/**
 * Concept: User
 * 
 * Orquesta la lógica de dominio con los puertos de infraestructura.
 * Actúa como un Application Service en términos DDD.
 */
public class UserConcept implements Concept {
    
    private static final Logger logger = LoggerFactory.getLogger(UserConcept.class);
    
    private final UserRepository userRepository;
    private final EmailService emailService;
    
    public UserConcept(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }
    
    @Override
    public String getName() {
        return "User";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "register" -> register(input);
            case "delete" -> delete(input);
            case "findByEmail" -> findByEmail(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    private ActionResult register(Map<String, Object> input) {
        try {
            // Extraer y validar inputs
            UUID userIdRaw = (UUID) input.get("user");
            String nameRaw = (String) input.get("name");
            String emailRaw = (String) input.get("email");
            
            // Crear Value Objects (validación incluida)
            UserId userId = new UserId(userIdRaw);
            Username username;
            Email email;
            
            try {
                username = Username.of(nameRaw);
            } catch (IllegalArgumentException e) {
                return new ActionResult.Failure(e.getMessage());
            }
            
            try {
                email = Email.of(emailRaw);
            } catch (IllegalArgumentException e) {
                return new ActionResult.Failure("Valid email is required");
            }
            
            // Verificar unicidad
            if (userRepository.existsByUsername(username)) {
                return new ActionResult.Failure("Username already exists");
            }
            if (userRepository.existsByEmail(email)) {
                return new ActionResult.Failure("Email already exists");
            }
            
            // Crear y guardar usuario
            User user = User.create(userId, username, email);
            userRepository.save(user);
            
            // Enviar email de bienvenida
            try {
                emailService.sendWelcomeEmail(email, username.value());
            } catch (Exception e) {
                logger.warn("Failed to send welcome email to {}", email, e);
                // No fallar el registro por esto
            }
            
            logger.info("User registered: {} ({})", username, userId);
            
            return new ActionResult.Success(Map.of("user", userId.value()));
            
        } catch (Exception e) {
            logger.error("Error registering user", e);
            return new ActionResult.Failure("Registration failed: " + e.getMessage());
        }
    }
    
    private ActionResult delete(Map<String, Object> input) {
        try {
            UUID userIdRaw = (UUID) input.get("user");
            UserId userId = new UserId(userIdRaw);
            
            if (userRepository.findById(userId).isEmpty()) {
                return new ActionResult.Failure("User not found");
            }
            
            userRepository.delete(userId);
            
            logger.info("User deleted: {}", userId);
            
            return new ActionResult.Success(Map.of(
                "user", userId.value(),
                "deleted", true
            ));
            
        } catch (Exception e) {
            logger.error("Error deleting user", e);
            return new ActionResult.Failure("Delete failed: " + e.getMessage());
        }
    }
    
    private ActionResult findByEmail(Map<String, Object> input) {
        try {
            String emailRaw = (String) input.get("email");
            Email email = Email.of(emailRaw);
            
            return userRepository.findByEmail(email)
                .map(user -> new ActionResult.Success(Map.of(
                    "user", user.getId().value(),
                    "name", user.getUsername().value(),
                    "email", user.getEmail().value()
                )))
                .orElse(new ActionResult.Failure("User not found"));
                
        } catch (IllegalArgumentException e) {
            return new ActionResult.Failure("Invalid email format");
        }
    }
    
    // Métodos de consulta para sincronizaciones
    public boolean exists(UUID userId) {
        return userRepository.findById(new UserId(userId)).isPresent();
    }
    
    public boolean existsByUsername(String username) {
        try {
            return userRepository.existsByUsername(Username.of(username));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
```

### `application/concepts/PasswordConcept.java`

```java
package com.example.features.registration.application.concepts;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.Password;
import com.example.features.registration.domain.model.UserId;
import com.example.features.registration.domain.ports.PasswordRepository;
import com.example.features.registration.domain.services.PasswordHasher;
import com.example.shared.domain.ActionResult;
import com.example.shared.domain.Concept;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Concept: Password
 * 
 * Gestiona las contraseñas de usuarios usando el servicio de dominio PasswordHasher.
 */
public class PasswordConcept implements Concept {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordConcept.class);
    
    private final PasswordRepository passwordRepository;
    private final PasswordHasher passwordHasher;
    
    public PasswordConcept(PasswordRepository passwordRepository, PasswordHasher passwordHasher) {
        this.passwordRepository = passwordRepository;
        this.passwordHasher = passwordHasher;
    }
    
    @Override
    public String getName() {
        return "Password";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "set" -> set(input);
            case "check" -> check(input);
            case "validate" -> validate(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    private ActionResult set(Map<String, Object> input) {
        try {
            UUID userIdRaw = (UUID) input.get("user");
            String passwordRaw = (String) input.get("password");
            
            UserId userId = new UserId(userIdRaw);
            Password password = Password.of(passwordRaw != null ? passwordRaw : "");
            
            // Validar contraseña
            List<String> errors = password.validate();
            if (!errors.isEmpty()) {
                return new ActionResult.Failure(String.join("; ", errors));
            }
            
            // Hashear y guardar
            HashedPassword hashedPassword = passwordHasher.hash(password);
            passwordRepository.save(userId, hashedPassword);
            
            logger.debug("Password set for user: {}", userId);
            
            return new ActionResult.Success(Map.of("user", userId.value()));
            
        } catch (Exception e) {
            logger.error("Error setting password", e);
            return new ActionResult.Failure("Failed to set password: " + e.getMessage());
        }
    }
    
    private ActionResult check(Map<String, Object> input) {
        try {
            UUID userIdRaw = (UUID) input.get("user");
            String passwordRaw = (String) input.get("password");
            
            UserId userId = new UserId(userIdRaw);
            Password password = Password.of(passwordRaw != null ? passwordRaw : "");
            
            return passwordRepository.findByUserId(userId)
                .map(storedPassword -> {
                    boolean valid = passwordHasher.verify(password, storedPassword);
                    return new ActionResult.Success(Map.of("valid", valid));
                })
                .orElse(new ActionResult.Failure("User has no password set"));
                
        } catch (Exception e) {
            logger.error("Error checking password", e);
            return new ActionResult.Failure("Failed to check password");
        }
    }
    
    private ActionResult validate(Map<String, Object> input) {
        String passwordRaw = (String) input.get("password");
        Password password = Password.of(passwordRaw != null ? passwordRaw : "");
        
        List<String> errors = password.validate();
        
        if (errors.isEmpty()) {
            return new ActionResult.Success(Map.of("valid", true));
        } else {
            return new ActionResult.Failure(String.join("; ", errors));
        }
    }
}
```

---

## 7. Tests

### Tests de Dominio (Value Objects)

#### `test/domain/model/EmailTest.java`

```java
package com.example.features.registration.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Email Value Object")
class EmailTest {
    
    @Test
    @DisplayName("debe crear email válido")
    void shouldCreateValidEmail() {
        Email email = Email.of("user@example.com");
        
        assertThat(email.value()).isEqualTo("user@example.com");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "user@example.com",
        "user.name@example.com",
        "user+tag@example.co.uk",
        "user123@sub.example.org"
    })
    @DisplayName("debe aceptar emails válidos")
    void shouldAcceptValidEmails(String validEmail) {
        assertThatCode(() -> Email.of(validEmail))
            .doesNotThrowAnyException();
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "invalid",
        "invalid@",
        "@example.com",
        "user@.com",
        "user@example",
        ""
    })
    @DisplayName("debe rechazar emails inválidos")
    void shouldRejectInvalidEmails(String invalidEmail) {
        assertThatThrownBy(() -> Email.of(invalidEmail))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid email");
    }
    
    @Test
    @DisplayName("debe rechazar email nulo")
    void shouldRejectNullEmail() {
        assertThatThrownBy(() -> Email.of(null))
            .isInstanceOf(NullPointerException.class);
    }
    
    @Test
    @DisplayName("emails iguales deben ser iguales")
    void equalEmailsShouldBeEqual() {
        Email email1 = Email.of("user@example.com");
        Email email2 = Email.of("user@example.com");
        
        assertThat(email1).isEqualTo(email2);
        assertThat(email1.hashCode()).isEqualTo(email2.hashCode());
    }
}
```

#### `test/domain/model/PasswordTest.java`

```java
package com.example.features.registration.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Password Value Object")
class PasswordTest {
    
    @Test
    @DisplayName("debe validar password completo correctamente")
    void shouldValidateCompletePassword() {
        Password password = Password.of("SecurePass123");
        
        assertThat(password.isValid()).isTrue();
        assertThat(password.validate()).isEmpty();
    }
    
    @Test
    @DisplayName("debe rechazar password corto")
    void shouldRejectShortPassword() {
        Password password = Password.of("Short1");
        
        assertThat(password.isValid()).isFalse();
        assertThat(password.validate())
            .anyMatch(error -> error.contains("8 characters"));
    }
    
    @Test
    @DisplayName("debe rechazar password sin mayúsculas")
    void shouldRejectPasswordWithoutUppercase() {
        Password password = Password.of("lowercase123");
        
        assertThat(password.isValid()).isFalse();
        assertThat(password.validate())
            .anyMatch(error -> error.contains("uppercase"));
    }
    
    @Test
    @DisplayName("debe rechazar password sin minúsculas")
    void shouldRejectPasswordWithoutLowercase() {
        Password password = Password.of("UPPERCASE123");
        
        assertThat(password.isValid()).isFalse();
        assertThat(password.validate())
            .anyMatch(error -> error.contains("lowercase"));
    }
    
    @Test
    @DisplayName("debe rechazar password sin dígitos")
    void shouldRejectPasswordWithoutDigits() {
        Password password = Password.of("NoDigitsHere");
        
        assertThat(password.isValid()).isFalse();
        assertThat(password.validate())
            .anyMatch(error -> error.contains("digit"));
    }
    
    @Test
    @DisplayName("debe retornar múltiples errores si aplican")
    void shouldReturnMultipleErrors() {
        Password password = Password.of("bad");
        
        List<String> errors = password.validate();
        
        assertThat(errors).hasSizeGreaterThan(1);
    }
    
    @Test
    @DisplayName("toString no debe exponer el password")
    void toStringShouldNotExposePassword() {
        Password password = Password.of("SecretPassword123");
        
        assertThat(password.toString())
            .doesNotContain("Secret")
            .contains("*");
    }
}
```

### Tests de Servicios de Dominio

#### `test/domain/services/PasswordHasherTest.java`

```java
package com.example.features.registration.domain.services;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.Password;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PasswordHasher Service")
class PasswordHasherTest {
    
    private PasswordHasher hasher;
    
    @BeforeEach
    void setUp() {
        hasher = new PasswordHasher();
    }
    
    @Test
    @DisplayName("debe hashear password correctamente")
    void shouldHashPassword() {
        Password password = Password.of("SecurePass123");
        
        HashedPassword hashed = hasher.hash(password);
        
        assertThat(hashed.hash()).isNotEmpty();
        assertThat(hashed.salt()).isNotEmpty();
        assertThat(hashed.hash()).isNotEqualTo(password.value());
    }
    
    @Test
    @DisplayName("debe verificar password correcto")
    void shouldVerifyCorrectPassword() {
        Password password = Password.of("SecurePass123");
        HashedPassword hashed = hasher.hash(password);
        
        boolean result = hasher.verify(password, hashed);
        
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("debe rechazar password incorrecto")
    void shouldRejectWrongPassword() {
        Password original = Password.of("SecurePass123");
        Password wrong = Password.of("WrongPass456");
        HashedPassword hashed = hasher.hash(original);
        
        boolean result = hasher.verify(wrong, hashed);
        
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("mismo password genera diferentes hashes")
    void samePasswordGeneratesDifferentHashes() {
        Password password = Password.of("SecurePass123");
        
        HashedPassword hash1 = hasher.hash(password);
        HashedPassword hash2 = hasher.hash(password);
        
        // Diferentes salts generan diferentes hashes
        assertThat(hash1.hash()).isNotEqualTo(hash2.hash());
        assertThat(hash1.salt()).isNotEqualTo(hash2.salt());
        
        // Pero ambos verifican correctamente
        assertThat(hasher.verify(password, hash1)).isTrue();
        assertThat(hasher.verify(password, hash2)).isTrue();
    }
}
```

### Tests de Application (Concepts con Fakes)

#### `test/application/concepts/UserConceptTest.java`

```java
package com.example.features.registration.application.concepts;

import com.example.features.registration.domain.ports.EmailService;
import com.example.features.registration.domain.ports.UserRepository;
import com.example.features.registration.infrastructure.persistence.inmemory.InMemoryUserRepository;
import com.example.features.registration.infrastructure.services.FakeEmailService;
import com.example.shared.domain.ActionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("UserConcept")
class UserConceptTest {
    
    private UserConcept userConcept;
    private InMemoryUserRepository userRepository;
    private FakeEmailService emailService;
    
    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        emailService = new FakeEmailService();
        userConcept = new UserConcept(userRepository, emailService);
    }
    
    @Nested
    @DisplayName("register action")
    class RegisterAction {
        
        @Test
        @DisplayName("debe registrar usuario y enviar email de bienvenida")
        void shouldRegisterUserAndSendWelcomeEmail() {
            UUID userId = UUID.randomUUID();
            String email = "john@example.com";
            
            ActionResult result = userConcept.execute("register", Map.of(
                "user", userId,
                "name", "john_doe",
                "email", email
            ));
            
            assertThat(result.isSuccess()).isTrue();
            assertThat(userConcept.exists(userId)).isTrue();
            assertThat(emailService.wasEmailSent("WELCOME", 
                com.example.features.registration.domain.model.Email.of(email))).isTrue();
        }
        
        @Test
        @DisplayName("debe fallar con username inválido")
        void shouldFailWithInvalidUsername() {
            ActionResult result = userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "ab",  // Muy corto
                "email", "test@example.com"
            ));
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.asFailure())
                .hasValueSatisfying(f -> 
                    assertThat(f.error()).contains("3 characters")
                );
        }
        
        @Test
        @DisplayName("debe fallar con email duplicado")
        void shouldFailWithDuplicateEmail() {
            userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "first_user",
                "email", "duplicate@example.com"
            ));
            
            ActionResult result = userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "second_user",
                "email", "duplicate@example.com"
            ));
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.asFailure())
                .hasValueSatisfying(f -> 
                    assertThat(f.error()).isEqualTo("Email already exists")
                );
        }
    }
    
    @Nested
    @DisplayName("delete action")
    class DeleteAction {
        
        @Test
        @DisplayName("debe eliminar usuario existente")
        void shouldDeleteExistingUser() {
            UUID userId = UUID.randomUUID();
            userConcept.execute("register", Map.of(
                "user", userId,
                "name", "to_delete",
                "email", "delete@example.com"
            ));
            
            ActionResult result = userConcept.execute("delete", Map.of("user", userId));
            
            assertThat(result.isSuccess()).isTrue();
            assertThat(userConcept.exists(userId)).isFalse();
        }
        
        @Test
        @DisplayName("debe liberar username después de eliminar")
        void shouldFreeUsernameAfterDelete() {
            UUID userId = UUID.randomUUID();
            userConcept.execute("register", Map.of(
                "user", userId,
                "name", "recyclable",
                "email", "recycle@example.com"
            ));
            
            userConcept.execute("delete", Map.of("user", userId));
            
            // Ahora podemos registrar con el mismo username
            ActionResult result = userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "recyclable",
                "email", "new@example.com"
            ));
            
            assertThat(result.isSuccess()).isTrue();
        }
    }
}
```

### Tests de Aceptación

#### `test/acceptance/RegistrationAcceptanceTest.java`

```java
package com.example.features.registration.acceptance;

import com.example.features.registration.application.concepts.PasswordConcept;
import com.example.features.registration.application.concepts.UserConcept;
import com.example.features.registration.application.syncs.CompensateFailedRegistrationSync;
import com.example.features.registration.application.syncs.RegistrationPasswordSync;
import com.example.features.registration.domain.services.PasswordHasher;
import com.example.features.registration.infrastructure.persistence.inmemory.InMemoryPasswordRepository;
import com.example.features.registration.infrastructure.persistence.inmemory.InMemoryUserRepository;
import com.example.features.registration.infrastructure.services.FakeEmailService;
import com.example.shared.FlowTestHelper;
import com.example.shared.application.SyncEngine;
import com.example.shared.domain.Concept;
import org.junit.jupiter.api.*;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Feature: Registro de Usuario")
class RegistrationAcceptanceTest {
    
    private SyncEngine engine;
    private UserConcept userConcept;
    private PasswordConcept passwordConcept;
    
    // Repositorios (para verificaciones)
    private InMemoryUserRepository userRepository;
    private InMemoryPasswordRepository passwordRepository;
    private FakeEmailService emailService;
    
    @BeforeEach
    void setUp() {
        // Configurar infraestructura
        userRepository = new InMemoryUserRepository();
        passwordRepository = new InMemoryPasswordRepository();
        emailService = new FakeEmailService();
        
        // Crear concepts con dependencias inyectadas
        userConcept = new UserConcept(userRepository, emailService);
        passwordConcept = new PasswordConcept(passwordRepository, new PasswordHasher());
        
        // Configurar engine
        Map<String, Concept> concepts = Map.of(
            "User", userConcept,
            "Password", passwordConcept
        );
        
        engine = new SyncEngine(concepts);
        engine.registerSynchronization(new RegistrationPasswordSync());
        engine.registerSynchronization(new CompensateFailedRegistrationSync());
    }
    
    @Nested
    @DisplayName("AC-1: Registro exitoso")
    class AC1_RegistroExitoso {
        
        @Test
        @DisplayName("""
            DADO que soy un visitante nuevo
            CUANDO me registro con datos válidos
            ENTONCES mi cuenta es creada
            Y mi contraseña es almacenada de forma segura
            Y recibo un email de bienvenida
            """)
        void registroExitosoCompleto() {
            // GIVEN
            UUID userId = UUID.randomUUID();
            String email = "john@example.com";
            
            // WHEN
            var result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", "john_doe",
                "email", email,
                "password", "SecurePass123"
            ));
            
            FlowTestHelper helper = FlowTestHelper.of(result)
                .logSummary("AC-1: Registro exitoso")
                .logDetails();
            
            // THEN - cuenta creada
            assertThat(helper.hasSuccessfulCompletion("User", "register")).isTrue();
            assertThat(userConcept.exists(userId)).isTrue();
            
            // AND - contraseña almacenada
            assertThat(helper.hasSuccessfulCompletion("Password", "set")).isTrue();
            assertThat(passwordRepository.existsByUserId(
                new com.example.features.registration.domain.model.UserId(userId)
            )).isTrue();
            
            // AND - email enviado
            assertThat(emailService.wasEmailSent("WELCOME", 
                com.example.features.registration.domain.model.Email.of(email)
            )).isTrue();
        }
    }
    
    @Nested
    @DisplayName("AC-2: Password seguro requerido")
    class AC2_PasswordSeguro {
        
        @Test
        @DisplayName("""
            DADO que intento registrarme con password débil
            CUANDO el registro se procesa
            ENTONCES la cuenta es eliminada (compensación)
            Y el username queda disponible
            """)
        void compensacionPorPasswordDebil() {
            // GIVEN
            UUID userId = UUID.randomUUID();
            String username = "weak_pass_user";
            
            // WHEN
            var result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", username,
                "email", "weak@example.com",
                "password", "weak"
            ));
            
            FlowTestHelper helper = FlowTestHelper.of(result)
                .logSummary("AC-2: Compensación por password débil")
                .logDetails();
            
            // THEN - secuencia correcta
            assertThat(helper.getActionSequence())
                .containsExactly("User/register", "Password/set", "User/delete");
            
            // AND - usuario eliminado
            assertThat(userConcept.exists(userId)).isFalse();
            assertThat(userConcept.existsByUsername(username)).isFalse();
            
            // AND - proveniencia correcta
            assertThat(helper.wasTriggeredBy("User", "delete", "CompensateFailedRegistration"))
                .isTrue();
        }
    }
}
```

---

## 8. Resumen: Dónde se Enfocan los Tests

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    PIRÁMIDE DE TESTS CON ARQUITECTURA REAL                  │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  🔺 ACCEPTANCE TESTS (Pocos, lentos, E2E)                                   │
│     └─► Verifican criterios de aceptación completos                        │
│     └─► Usan infraestructura FAKE (InMemory*, Fake*)                        │
│     └─► Prueban flujos completos con sincronizaciones                       │
│                                                                             │
│  🔷 INTEGRATION TESTS (Concepts con Fakes)                                  │
│     └─► Verifican que Concepts orquestan correctamente                      │
│     └─► Inyectan repositorios y servicios FAKE                             │
│     └─► NO prueban sincronizaciones                                         │
│                                                                             │
│  🟢 UNIT TESTS (Muchos, rápidos, sin I/O)                                   │
│     └─► Value Objects: Email, Username, Password                            │
│     └─► Domain Services: PasswordHasher                                     │
│     └─► Entities: User                                                      │
│     └─► ¡Aquí está el NÚCLEO del negocio!                                  │
│                                                                             │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ❌ NO SE TESTEAN UNITARIAMENTE:                                            │
│     └─► InMemoryUserRepository (es un fake, no lógica de negocio)          │
│     └─► JpaUserRepository (se testea con tests de integración DB)          │
│     └─► SmtpEmailService (se testea con tests de contrato/integración)     │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

Los **tests unitarios del dominio** son los más importantes porque:
1. Son **rápidos** (sin I/O)
2. Son **determinísticos** (sin dependencias externas)
3. Prueban las **reglas de negocio** (validaciones, invariantes)
4. Sirven como **documentación ejecutable** del dominiog
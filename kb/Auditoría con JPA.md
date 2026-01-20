¡Excelente! Vamos a completar la auditoría automática agregando:

---

## 📝 Auditoría de Actualización:

- ✅ `@LastModifiedDate`: registra la **fecha** de la última modificación.
- ✅ `@LastModifiedBy`: registra el **usuario** que realizó la última modificación.

---

# 🛠️ Implementación paso a paso

---

## 📁 1. Actualiza la clase base de auditoría

Extendemos la clase `BaseEntidadAuditada` para incluir los campos de modificación:

```java
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntidadAuditada {

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant creadoEn;

    @CreatedBy
    @Column(nullable = false, updatable = false)
    private String creadoPor;

    @LastModifiedDate
    @Column
    private Instant actualizadoEn;

    @LastModifiedBy
    @Column
    private String actualizadoPor;

    // Getters
    public Instant getCreadoEn() {
        return creadoEn;
    }

    public String getCreadoPor() {
        return creadoPor;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }

    public String getActualizadoPor() {
        return actualizadoPor;
    }
}
```

---

## ✅ 2. No necesitas cambios en tus entidades

Tu clase `Usuario` queda **igual**, ya que hereda de `BaseEntidadAuditada`:

```java
@Entity
@Table(name = "usuarios")
public class Usuario extends BaseEntidadAuditada {
    // ...
}
```

---

## 🔄 3. Actualiza el `auditorProvider` si no lo habías hecho

Si usas Spring Security:

```java
@Bean
public AuditorAware<String> auditorProvider() {
    return () -> {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return Optional.ofNullable(auth.getName()); // o getPrincipal().getUsername()
        }
        return Optional.of("sistema"); // fallback si no estás autenticado
    };
}
```

---

## 🧪 4. Prueba crear y actualizar un registro

### Crear

```java
Usuario nuevo = new Usuario("Laura", "laura@example.com");
usuarioRepository.save(nuevo);
```

✅ Se llenan `creadoEn`, `creadoPor`

---

### Actualizar

```java
Usuario existente = usuarioRepository.findById(1L).orElseThrow();
existente.setNombre("Laura Actualizada");
usuarioRepository.save(existente);
```

✅ Se llenan `actualizadoEn`, `actualizadoPor`

---

## 🧾 Tabla resultante (PostgreSQL)

```sql
CREATE TABLE usuarios (
    id BIGINT PRIMARY KEY,
    nombre TEXT,
    email TEXT,
    creado_en TIMESTAMP NOT NULL,
    creado_por TEXT NOT NULL,
    actualizado_en TIMESTAMP,
    actualizado_por TEXT
);
```

---

## 🔍 Ejemplo JSON de la respuesta

```json
{
  "id": 1,
  "nombre": "Laura Actualizada",
  "email": "laura@example.com",
  "creadoEn": "2024-01-01T10:00:00Z",
  "creadoPor": "admin",
  "actualizadoEn": "2025-04-19T21:45:00Z",
  "actualizadoPor": "soporte"
}
```

---

## 🧠 Consejos útiles

| Consejo | Detalle |
|--------|---------|
| Usa `Instant` para tiempos UTC | Más portable y compatible |
| Define `nullable = false` solo para `created*` | Los campos `updated*` pueden ser nulos hasta la primera modificación |
| Aplica auditoría a todas tus entidades base | Simplemente hereda `BaseEntidadAuditada` |

---

## ✅ Conclusión

Con este setup:

- 🎯 Tienes auditoría **automática, completa y desacoplada**.
- 👤 Compatible con Spring Security para saber **quién hizo el cambio**.
- 🔄 Funciona tanto para **creación** como **modificación**.
- 🟢 No necesitas modificar tu lógica de negocio para mantener trazabilidad.

---

¿Te gustaría también agregar auditoría a nivel de base de datos (triggers, historial de cambios) o mantener una tabla de logs de auditoría externa?
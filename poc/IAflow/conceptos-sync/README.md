# Conceptos y Sincronizaciones - Demo

Este proyecto demuestra la implementación del patrón "Conceptos y Sincronizaciones" descrito en el paper "Lo Que Ves Es Lo Que Hace: Un Patrón Estructural para Software Legible".

## Arquitectura

El patrón separa la lógica de negocio en:
- **Conceptos**: Módulos independientes que encapsulan un propósito en el mundo (Usuario, Password, Perfil)
- **Sincronizaciones**: Reglas declarativas que coordinan conceptos sin acoplamiento directo

### Patrón "Validar Antes de Crear"

Este ejemplo implementa el flujo de registro de usuario resolviendo el problema de compensación:

**Flujo Correcto:**
1. `Web/request` → `Password/validar` (valida ANTES)
2. `Password/validar[éxito]` → `Usuario/registrar`
3. `Usuario/registrar[éxito]` → `Password/establecer`
4. `Usuario/registrar[éxito]` → `Perfil/crear`
5. `Perfil/crear[éxito]` → `Web/responder`

**Problema Evitado:**
- No se crea usuario si el password es inválido
- No hay necesidad de "compensación" (rollback)

## Ejecutar el Proyecto

```bash
# Compilar
mvn clean compile

# Ejecutar tests
mvn test

# Ejecutar aplicación
mvn spring-boot:run
```

## API de Registro

```bash
POST /api/users
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "ValidPass123"
}
```

### Respuesta Exitosa (201)
```json
{
  "user": {
    "id": "uuid",
    "username": "testuser",
    "email": "test@example.com"
  }
}
```

### Respuesta de Error (422)
```json
{
  "error": "PASS_SHORT",
  "message": "La contraseña debe tener al menos 8 caracteres"
}
```

## Reglas de Validación de Password

- Mínimo 8 caracteres
- Al menos una mayúscula
- Al menos una minúscula
- Al menos un número

## Estructura del Proyecto

```
src/
├── main/java/com/example/conceptos/
│   ├── nucleo/                          # Framework base
│   │   ├── concepto/                    # DSL para conceptos
│   │   └── sincronizacion/              # Motor de syncs
│   ├── conceptos/                       # Implementaciones
│   │   ├── password/
│   │   ├── usuario/
│   │   ├── perfil/
│   │   └── web/
│   ├── sincronizaciones/                # Reglas de negocio
│   └── aplicacion/                      # Configuración Spring
└── test/java/com/example/conceptos/
    └── integracion/                     # Tests end-to-end
```

## Beneficios del Patrón

1. **Legibilidad**: "Lo que ves es lo que hace" - el código refleja directamente el comportamiento deseado
2. **Modularidad**: Conceptos independientes, fácil testing y evolución
3. **Consistencia**: Sincronizaciones garantizan invariantes del negocio
4. **Debugging**: Procedencia completa de cada acción ejecutada
5. **IA-Friendly**: Especificaciones declarativas fáciles de generar por LLMs

## Base de Datos

Usa H2 en memoria. Accede a la consola en: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (vacío)
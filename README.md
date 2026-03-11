# ForoHub - API REST con Spring Boot

## Descripción

ForoHub es una API REST desarrollada con **Spring Boot** que replica el funcionamiento de un foro a nivel de back end. El foro es un espacio donde los participantes de una plataforma educativa pueden plantear sus preguntas sobre determinados tópicos, y esta API se encarga de gestionar la creación, consulta, actualización y eliminación de dichos tópicos.

Este proyecto fue desarrollado como parte del **Challenge Back End - Alura Latam / Oracle Next Education (ONE)**.

## Funcionalidades

La API implementa un CRUD completo para la gestión de tópicos:

- **Crear un nuevo tópico** – `POST /topicos`
- **Listar todos los tópicos** – `GET /topicos` (con paginación y ordenamiento por fecha)
- **Detalle de un tópico** – `GET /topicos/{id}`
- **Actualizar un tópico** – `PUT /topicos/{id}`
- **Eliminar un tópico** – `DELETE /topicos/{id}`
- **Autenticación de usuarios** – `POST /login` (genera token JWT)

### Reglas de negocio

- Todos los campos son obligatorios al registrar un tópico.
- No se permiten tópicos duplicados (mismo título y mensaje).
- Solo usuarios autenticados pueden interactuar con la API.
- Se valida la existencia del tópico antes de actualizar o eliminar.

### Funcionalidades opcionales implementadas

- Paginación con `@PageableDefault` (10 resultados por página).
- Ordenamiento por fecha de creación en orden ascendente.
- Filtrado de tópicos por nombre de curso y año específico.

## Tecnologías utilizadas

- **Java 17**
- **Spring Boot 3.3.0**
- **Maven**
- **Spring Data JPA** – persistencia de datos
- **Flyway** – migraciones de base de datos
- **MySQL 8** – base de datos relacional
- **Spring Security** – autenticación y autorización
- **JWT (JSON Web Token)** – tokens de autenticación (Auth0 java-jwt)
- **Lombok** – reducción de código boilerplate
- **Bean Validation** – validación de datos de entrada
- **SpringDoc OpenAPI** – documentación interactiva (Swagger UI)

## Requisitos previos

- Java JDK 17 o superior
- Maven 4 o superior
- MySQL 8 o superior

## Configuración del proyecto

### 1. Crear la base de datos

```sql
CREATE DATABASE forohub;
```

### 2. Configurar credenciales

Editar el archivo `src/main/resources/application.properties` (usa variables de entorno):

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/forohub?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
```

### 3. Configurar la clave secreta JWT

Puedes definir la variable de entorno `JWT_SECRET` o usar el valor por defecto configurado en `application.properties`:

```properties
api.security.secret=${JWT_SECRET:dev-secret-change-me}
```

### 4. Ejecutar la aplicación

```bash
./mvnw spring-boot:run
```

Las migraciones de Flyway se ejecutarán automáticamente al iniciar la aplicación.

## Endpoints de la API

### Autenticación

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/login` | Autenticación de usuario, retorna token JWT |

**Body de ejemplo:**
```json
{
    "login": "usuario@email.com",
    "clave": "123456"
}
```

**Respuesta:**
```json
{
    "jwTtoken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Tópicos

> Todos los endpoints de tópicos requieren autenticación. Enviar el header:
> `Authorization: Bearer {token}`

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/topicos` | Registrar un nuevo tópico |
| GET | `/topicos` | Listar tópicos (paginado) |
| GET | `/topicos/{id}` | Ver detalle de un tópico |
| PUT | `/topicos/{id}` | Actualizar un tópico |
| DELETE | `/topicos/{id}` | Eliminar un tópico |

**POST /topicos – Body de ejemplo:**
```json
{
    "titulo": "¿Cómo usar Spring Security?",
    "mensaje": "Tengo una duda sobre la configuración de Spring Security con JWT...",
    "autor": "Juan Pérez",
    "curso": "Spring Boot 3"
}
```

**GET /topicos – Parámetros opcionales:**
- `page` – número de página (default: 0)
- `size` – cantidad por página (default: 10)
- `curso` – filtrar por nombre de curso
- `anio` – filtrar por año de creación

**GET /topicos – Respuesta de ejemplo:**
```json
{
    "content": [
        {
            "id": 1,
            "titulo": "¿Cómo usar Spring Security?",
            "mensaje": "Tengo una duda sobre la configuración...",
            "fechaCreacion": "2026-03-10T15:30:00",
            "status": "ABIERTO",
            "autor": "Juan Pérez",
            "curso": "Spring Boot 3"
        }
    ],
    "totalPages": 1,
    "totalElements": 1
}
```

## Guía de pruebas con Postman (recomendada para demo)

Esta sección documenta el flujo real para presentar el funcionamiento actual de la API.

### 1) Verificar que la app esté arriba

Cuando la app inicia correctamente, en logs debes ver algo como:

- `Tomcat started on port 8080 (http)`
- `Started ApiApplication`

Base URL para Postman:

- `http://localhost:8080`

### 2) Preparar entorno en Postman

Crear un Environment con estas variables:

- `baseUrl` = `http://localhost:8080`
- `token` = (vacío al inicio)

### 3) Asegurar usuario para login

El endpoint `/login` valida contra tabla `usuarios` y la contraseña debe estar en formato BCrypt.

Ejemplo SQL de inserción (si necesitas usuario de prueba):

```sql
INSERT INTO usuarios (login, clave)
VALUES ('admin@forohub.com', '$2a$10$7QJ6rM6j8M4j9xNw8Qj6RuQqv8M9I0D2m7xj4m9QF4x4z8W9n2j3a');
```

### 4) Request 1 - Login

Método: `POST`
URL: `{{baseUrl}}/login`
Headers:

- `Content-Type: application/json`

Body:

```json
{
    "login": "admin@forohub.com",
    "clave": "123456"
}
```

Respuesta esperada `200 OK`:

```json
{
    "jwTtoken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

Script en la pestaña Tests de Postman para guardar token automáticamente:

```javascript
const body = pm.response.json();
pm.environment.set("token", body.jwTtoken);
```

### 5) Requests protegidas - CRUD de tópicos

En cada request protegida agrega:

- `Authorization: Bearer {{token}}`

#### 5.1 Crear tópico

Método: `POST`
URL: `{{baseUrl}}/topicos`

Body:

```json
{
    "titulo": "Duda con Spring Security",
    "mensaje": "Como valido JWT en cada request?",
    "autor": "Juan Perez",
    "curso": "Spring Boot 3"
}
```

Esperado: `201 Created` + objeto creado.

#### 5.2 Listar tópicos

Método: `GET`
URL: `{{baseUrl}}/topicos`

Opcionales:

- `{{baseUrl}}/topicos?page=0&size=10`
- `{{baseUrl}}/topicos?curso=Spring&anio=2026`

Esperado: `200 OK` + estructura paginada (`content`, `totalElements`, etc.).

#### 5.3 Detalle por id

Método: `GET`
URL: `{{baseUrl}}/topicos/1`

Esperado: `200 OK` si existe, `404` si no existe.

#### 5.4 Actualizar tópico

Método: `PUT`
URL: `{{baseUrl}}/topicos/1`

Body:

```json
{
    "titulo": "Duda resuelta de Spring Security",
    "mensaje": "Ya pude validar JWT con filtro",
    "autor": "Juan Perez",
    "curso": "Spring Boot 3",
    "status": "RESUELTO"
}
```

Esperado: `200 OK` + objeto actualizado.

#### 5.5 Eliminar tópico

Método: `DELETE`
URL: `{{baseUrl}}/topicos/1`

Esperado: `204 No Content`.

### 6) Casos de validación para mostrar en demo

- Sin token en `GET /topicos`: `401/403`.
- Crear tópico duplicado (mismo título y mensaje): `400` con mensaje de negocio.
- `GET /topicos/{id}` con id inexistente: `404`.

### 7) Colección sugerida en Postman

Orden recomendado para una demo:

1. Login
2. Crear tópico
3. Listar tópicos
4. Detalle de tópico
5. Actualizar tópico
6. Eliminar tópico
7. Listar nuevamente para comprobar eliminación

Con este flujo muestras autenticación JWT, control de acceso, CRUD completo y reglas de negocio.

## Estructura del proyecto

```
src/main/java/med/voll/api/
├── ApiApplication.java
├── controller/
│   ├── AutenticacionController.java    # Login y generación de JWT
│   └── TopicoController.java           # CRUD de tópicos
├── domain/
│   ├── ValidacionException.java
│   ├── topico/
│   │   ├── Topico.java                 # Entidad JPA
│   │   ├── StatusTopico.java           # Enum de estados
│   │   ├── TopicoRepository.java       # Repositorio JPA
│   │   ├── DatosRegistroTopico.java    # DTO para registro
│   │   ├── DatosActualizarTopico.java  # DTO para actualización
│   │   ├── DatosListadoTopico.java     # DTO para listado
│   │   └── DatosRespuestaTopico.java   # DTO para respuesta
│   └── usuarios/
│       ├── Usuario.java                # Entidad con UserDetails
│       ├── UsuarioRepository.java
│       └── DatosAutenticacionUsuario.java
└── infra/
    ├── errores/
    │   └── TratadorDeErrores.java      # Manejo global de excepciones
    ├── security/
    │   ├── SecurityConfigurations.java # Configuración de Spring Security
    │   ├── SecurityFilter.java         # Filtro de validación de JWT
    │   ├── TokenService.java           # Generación y validación de tokens
    │   ├── AutenticacionService.java   # UserDetailsService
    │   └── DatosJWTToken.java          # DTO del token
    └── springdoc/
        └── SpringDocConfiguration.java # Configuración de Swagger
```

## Documentación interactiva

La API cuenta con documentación Swagger UI accesible en:

```
http://localhost:8080/swagger-ui.html
```

## Diagrama de base de datos

La tabla principal del proyecto:

```
┌─────────────────────────┐
│        topicos          │
├─────────────────────────┤
│ id BIGINT PK AI         │
│ titulo VARCHAR(255)     │
│ mensaje TEXT            │
│ fecha_creacion DATETIME │
│ status VARCHAR(50)      │
│ autor VARCHAR(255)      │
│ curso VARCHAR(255)      │
└─────────────────────────┘

┌─────────────────────────┐
│        usuarios         │
├─────────────────────────┤
│ id BIGINT PK AI         │
│ login VARCHAR(100)      │
│ clave VARCHAR(300)      │
└─────────────────────────┘
```

## Autor

Desarrollado como parte del programa **Oracle Next Education (ONE) - Alura Latam**.

## Badge

![Badge Challenge ForoHub](https://img.shields.io/badge/Challenge-ForoHub-blue)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.0-green)

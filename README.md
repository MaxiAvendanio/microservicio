# vetSystem_Avendanio_2C · Patitas Felices

Sistema de gestión para una clínica veterinaria, construido con **microservicios** en Spring Boot y Spring Cloud.
Permite administrar dueños, mascotas y veterinarios, y dar, reprogramar y cancelar turnos desde una interfaz web.

## Arquitectura

Cuatro microservicios de negocio, cada uno con su propia base de datos, y tres de infraestructura:

| Servicio | Puerto | Responsabilidad | Base de datos |
| --- | --- | --- | --- |
| `config-server` | 8888 | Configuración centralizada de todos los servicios | - |
| `eureka-server` | 8761 | Registro y descubrimiento de servicios | - |
| `ms-gateway` | 8080 | Puerta de entrada única; enruta `/api/**` y sirve el frontend | - |
| `ms-duenio` | 8081 | ABM de dueños | `duenio_db` |
| `ms-mascota` | 8082 | ABM de mascotas, listado por dueño | `mascota_db` |
| `ms-turno` | 8083 | Turnos: alta, reprogramación, cancelación, historial y agenda | `turno_db` |
| `ms-veterinario` | 8084 | ABM de veterinarios, filtro por especialidad | `veterinario_db` |

- **Comunicación entre servicios:** `ms-turno` valida que la mascota y el veterinario existan llamando a `ms-mascota` y `ms-veterinario` con **OpenFeign**, protegido con un **circuit breaker** (Resilience4j). Si un servicio no responde, devuelve 503 en lugar de quedarse esperando.
- **Datos:** cada microservicio es dueño de sus datos. `ms-turno` guarda solo los IDs de la mascota y del veterinario.
- **Arquitectura interna:** cada microservicio sigue la **arquitectura hexagonal** (puertos y adaptadores):

```
com.patitas
├── domain          modelo, excepciones y puertos (interfaces)
│   ├── model
│   ├── exception
│   └── port
│       ├── in      lo que el servicio ofrece
│       └── out     lo que el servicio necesita (base de datos, otros servicios)
├── application     reglas de negocio (implementa los puertos de entrada)
└── adapter
    ├── in/web      controllers, DTOs, mappers y manejo de errores
    └── out         persistencia (JPA) y clientes Feign
```

## Tecnologías

- Java 21
- Spring Boot 4.1 · Spring Cloud 2025.1
- Spring Cloud Config Server
- Netflix Eureka
- Spring Cloud Gateway
- OpenFeign + Resilience4j (circuit breaker)
- Spring Data JPA + MySQL 8
- Bean Validation
- Springdoc OpenAPI (Swagger)
- Lombok
- Bootstrap 5 (frontend)
- Maven (proyecto multimódulo)

## Cómo levantar el proyecto

### Requisitos previos

- **JDK 21** o superior
- **MySQL 8** corriendo en `localhost:3306` con usuario `root` y contraseña `root`
  (se cambia en `config-server/src/main/resources/config/`). Las bases se crean solas al arrancar.
- Maven, o el wrapper `mvnw` incluido en el proyecto

### Orden de arranque

Los servicios dependen unos de otros, así que hay que levantarlos en este orden:

1. `config-server`
2. `eureka-server`
3. `ms-duenio`, `ms-mascota` y `ms-veterinario`
4. `ms-turno`
5. `ms-gateway`

Desde la raíz del proyecto, compilar todo:

```bash
./mvnw clean package -DskipTests
```

y levantar cada servicio en el orden indicado (desde el IDE o con `java -jar <modulo>/target/<modulo>-1.0.0.jar`).

### Accesos

| Qué | URL |
| --- | --- |
| Aplicación web | http://localhost:8080 |
| Panel de Eureka | http://localhost:8761 |
| Swagger de cada servicio | http://localhost:8081/swagger-ui.html (8082, 8083, 8084) |

## Endpoints principales

Todos se acceden a través del Gateway (`http://localhost:8080`).

| Recurso | Endpoints |
| --- | --- |
| Dueños | `GET/POST /api/duenio`, `GET/PUT/DELETE /api/duenio/{id}` |
| Mascotas | `GET/POST /api/mascotas`, `GET/PUT/DELETE /api/mascotas/{id}`, `GET /api/mascotas/duenio/{id}` |
| Veterinarios | `GET/POST /api/veterinarios`, `GET/PUT/DELETE /api/veterinarios/{id}` |
| Turnos | `GET/POST /api/turnos`, `GET/PUT /api/turnos/{id}`, `PATCH /api/turnos/{id}/cancelar`, `GET /api/turnos/mascota/{id}`, `GET /api/turnos/veterinario/{id}?fecha=yyyy-MM-dd` |

### Reglas de negocio de turnos

- Horario de 08:00 a 18:00, en punto o y media.
- Un veterinario no puede tener dos turnos a la misma hora (409 Conflict).
- Cancelar no borra el turno: cambia su estado a `CANCELADO` y libera el horario.

## Pendientes

- **Seguridad con JWT:** el módulo `ms-auth` está creado pero no implementado. El plan es que emita el token en el login y que el Gateway lo valide en cada pedido.
- Tests automatizados.

## Autor

Maximiliano Ariel Avendaño · Universidad de Palermo

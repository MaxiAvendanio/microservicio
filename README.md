# Patitas Felices · Clínica veterinaria con microservicios
 
Sistema de gestión para una clínica veterinaria, construido con **microservicios** en Spring Boot y Spring Cloud, con **arquitectura hexagonal** en cada servicio y **autenticación con JWT**. Permite administrar dueños, mascotas y veterinarios, y dar, reprogramar y cancelar turnos desde una interfaz web con login.
 
Es la **segunda etapa** del proyecto. La primera es una API monolítica en capas con el mismo dominio:
👉 **[MaxiAvendanio/vetSystem_Avendanio_2C](https://github.com/MaxiAvendanio/vetSystem_Avendanio_2C)**
 
Proyecto académico y personal (Universidad de Palermo, 2026). Lo sigo extendiendo para aprender Java, Spring Cloud y arquitectura hexagonal; mi experiencia previa es en C# / .NET.
 
## Arquitectura
 
```mermaid
flowchart LR
    U[Navegador] --> GW["ms-gateway :8080<br/>valida JWT · enruta · sirve el frontend"]
    GW --> AUTH["ms-auth :8085<br/>login · registro · emite JWT"]
    GW --> D["ms-duenio :8081"]
    GW --> M["ms-mascota :8082"]
    GW --> V["ms-veterinario :8084"]
    GW --> T["ms-turno :8083"]
    T -- OpenFeign + circuit breaker --> M
    T -- OpenFeign + circuit breaker --> V
    CS[(config-server :8888)] -. configuración .-> GW & AUTH & D & M & V & T
    EU[(eureka-server :8761)] -. descubrimiento .-> GW & AUTH & D & M & V & T
```
 
| Servicio | Puerto | Responsabilidad | Base de datos |
| --- | --- | --- | --- |
| `config-server` | 8888 | Configuración centralizada de todos los servicios | - |
| `eureka-server` | 8761 | Registro y descubrimiento de servicios | - |
| `ms-gateway` | 8080 | Puerta de entrada única: valida el JWT, enruta `/api/**` y `/auth/**` y sirve el frontend | - |
| `ms-auth` | 8085 | Registro, login y emisión de tokens JWT; usuarios y roles | `patitas_auth` |
| `ms-duenio` | 8081 | ABM de dueños | `duenio_db` |
| `ms-mascota` | 8082 | ABM de mascotas, listado por dueño | `mascota_db` |
| `ms-turno` | 8083 | Turnos: alta, reprogramación, cancelación, historial y agenda | `turno_db` |
| `ms-veterinario` | 8084 | ABM de veterinarios, filtro por especialidad | `veterinario_db` |
 
**Decisiones principales**
 
- **Cada microservicio es dueño de sus datos.** No hay foreign keys entre bases: `ms-turno` guarda solo los IDs de la mascota y del veterinario, y los valida llamando a sus servicios.
- **Comunicación síncrona con OpenFeign**, protegida con **circuit breaker y time limiter** (Resilience4j). Si un servicio no responde, la llamada falla rápido con un 503 en lugar de quedarse esperando.
- **Resiliencia también en el Gateway:** cada ruta tiene su circuit breaker y un fallback que devuelve un mensaje claro cuando el servicio está caído.
- **Configuración externa:** ningún servicio tiene su configuración adentro; la toman del Config Server al arrancar.
## Seguridad
 
1. `ms-auth` registra usuarios (password con hash **BCrypt**) y, en el login, emite un **JWT firmado con HMAC-SHA** con el usuario y su rol, válido por 24 horas.
2. El **Gateway** valida la firma y el vencimiento del token en un filtro global (`AuthenticationFilter`) antes de enrutar cualquier pedido; solo `/auth/**` pasa sin token. Sin token válido responde **401**.
   Si el token es válido, le agrega al pedido los headers `X-Auth-User` y `X-Auth-Rol`. Así los microservicios saben quién hace el pedido sin volver a validar el token; si el cliente los manda a mano, el Gateway los pisa con los valores del token.
3. **Roles:** `ADMIN`, `VETERINARIO` y `CLIENTE`.
   - El registro público siempre crea usuarios `CLIENTE`; el rol lo decide el backend, nunca el cliente.
   - Al arrancar, `ms-auth` crea un usuario `ADMIN` si no existe (lo hace un `CommandLineRunner`, que es un adaptador de entrada).
4. El **frontend** guarda el token, lo manda en cada pedido (`Authorization: Bearer ...`) y muestra el menú según el rol.
5. Login inválido → **401** con un mensaje genérico ("usuario o contraseña incorrectos"), sin revelar si el usuario existe.
> La clave de firma y la password del admin tienen valores por defecto para poder probar el proyecto en local. En un entorno real se definen con las variables de entorno `JWT_SECRET` y `ADMIN_PASSWORD`.
 
## Arquitectura interna: hexagonal
 
Cada microservicio separa el negocio de los detalles técnicos (puertos y adaptadores):
 
```
com.patitas
├── domain          modelo, excepciones y puertos (interfaces)
│   ├── model
│   ├── exception
│   └── port
│       ├── in      lo que el servicio ofrece (casos de uso)
│       └── out     lo que el servicio necesita (base de datos, otros servicios)
├── application     reglas de negocio (implementa los puertos de entrada)
└── adapter
    ├── in          lo que dispara al servicio: controllers REST, tareas de arranque
    └── out         lo que el servicio usa: persistencia JPA, clientes Feign
```
 
Los casos de uso dependen de interfaces (`port/out`), no de JPA ni de Feign. El manejo de errores está centralizado en cada servicio con `@RestControllerAdvice`, con una respuesta uniforme: `{timestamp, status, error, mensaje, path}`.
 
## Tecnologías
 
Java 21 · Spring Boot 4.1 · Spring Cloud 2025.1 (Config Server, Netflix Eureka, Gateway, OpenFeign) · Resilience4j · Spring Security · JWT (jjwt) · Spring Data JPA + MySQL 8 · Bean Validation · springdoc-openapi · Lombok · Maven multimódulo · Bootstrap 5
 
## Cómo levantarlo
 
### Requisitos
 
- **JDK 21** o superior
- **MySQL 8** en `localhost:3306` con usuario `root` y contraseña `root`. Se cambia en `config-server/src/main/resources/config/`. Las bases se crean solas al arrancar.
### Con los scripts (Windows)
 
Desde la carpeta `patitas-felices/`:
 
```powershell
.\levantar.bat                 # compila todo y levanta los servicios en orden
.\levantar.bat -SinCompilar    # usa los .jar ya compilados
.\detener.bat                  # frena todo
```
 
El script espera a que cada servicio esté listo (Config Server respondiendo, servicios registrados en Eureka) antes de arrancar el siguiente, y avisa si algo falla.
 
### A mano
 
```bash
cd patitas-felices
./mvnw clean package -DskipTests
```
 
Después hay que levantar cada servicio en este orden, porque dependen unos de otros:
 
1. `config-server`
2. `eureka-server`
3. `ms-auth`, `ms-duenio`, `ms-mascota` y `ms-veterinario`
4. `ms-turno`
5. `ms-gateway`
Cada uno se levanta con `java -jar <modulo>/target/<modulo>-1.0.0.jar` o desde el IDE.
 
### Accesos
 
| Qué | URL |
| --- | --- |
| Aplicación web | http://localhost:8080 (usuario inicial: `admin` / `admin1234`) |
| Panel de Eureka | http://localhost:8761 |
| Swagger de cada servicio | http://localhost:8081/swagger-ui.html (8082, 8083, 8084) |
 
## Endpoints principales
 
Todos pasan por el Gateway (`http://localhost:8080`). Los de `/api/**` requieren el header `Authorization: Bearer <token>`.
 
| Recurso | Endpoints |
| --- | --- |
| Autenticación | `POST /auth/register` · `POST /auth/login` → `{ "token": "..." }` |
| Dueños | `GET/POST /api/duenio` · `GET/PUT/DELETE /api/duenio/{id}` |
| Mascotas | `GET/POST /api/mascotas` · `GET/PUT/DELETE /api/mascotas/{id}` · `GET /api/mascotas/duenio/{id}` |
| Veterinarios | `GET/POST /api/veterinarios` · `GET/PUT/DELETE /api/veterinarios/{id}` |
| Turnos | `GET/POST /api/turnos` · `GET/PUT /api/turnos/{id}` · `PATCH /api/turnos/{id}/cancelar` · `GET /api/turnos/mascota/{id}` · `GET /api/turnos/veterinario/{id}?fecha=yyyy-MM-dd` |
 
### Reglas de negocio de turnos
 
- Horario de 08:00 a 18:00, en punto o y media.
- Un veterinario no puede tener dos turnos a la misma hora (409 Conflict).
- Cancelar no borra el turno: cambia su estado a `CANCELADO` y libera el horario.
## Estado y próximos pasos
 
**Funcionando:** los 8 servicios, la autenticación JWT con roles, el admin inicial, el frontend con login y menú por rol, y los circuit breakers.
 
**Próximos pasos:**
- [ ] **Autorización por rol en el Gateway:** reglas por ruta y método, con **403** si el rol no alcanza. Hoy el rol solo se usa en el frontend.
- [ ] **Vincular usuario y dueño**, para que un cliente vea solo sus mascotas y turnos y un veterinario solo su agenda, usando el `X-Auth-User` que ya llega desde el Gateway.
- [ ] **Generación de tokens como puerto de salida** en `ms-auth`, para que el caso de uso no dependa de JWT.
- [ ] **Tests unitarios** de los casos de uso con JUnit 5 y Mockito.
## Autor
 
**Maximiliano Ariel Avendaño** · [LinkedIn](https://www.linkedin.com/in/maxiavenda%C3%B1o/) · Universidad de Palermo
 

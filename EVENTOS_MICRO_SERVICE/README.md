# Microservicio de Eventos

Propietario de **festivales, pases y entradas**. Implementado con Spring Boot 3
y JdbcTemplate (patrón DAO). El contrato de la API está en
`OpenApi/EVENTOS_MICROSERVICE.yaml`.

## Puesta en marcha

Requisitos: Java 17 o superior y Maven.

### 1. Configurar (solo la primera vez)

```powershell
copy .env.example .env
```

En Linux/macOS: `cp .env.example .env`.

### 2. Arrancar el servicio

```powershell
mvn spring-boot:run
```

- API: http://localhost:8083/api (por ejemplo, http://localhost:8083/api/festivales)
- Documentación interactiva: http://localhost:8083/swagger-ui.html

Hay que lanzarlo desde la carpeta `EVENTOS_MICRO_SERVICE`, porque ahí se leen
el `.env` y la base de datos H2 (`data/`).

## Base de datos: H2 o MySQL

El mismo código funciona con las dos; solo cambia el `.env`:

- **H2 (por defecto)**: con `EVENTOS_DATABASE_URL=` vacía, se crea sola en
  `data/eventos.mv.db`. No hay que instalar nada.
- **MySQL**: crea la base de datos vacía y pon su URL en el `.env`:

  ```sql
  CREATE DATABASE eventos CHARACTER SET utf8mb4;
  ```

  ```
  EVENTOS_DATABASE_URL=jdbc:mysql://localhost:3306/eventos?useUnicode=true&characterEncoding=UTF-8
  EVENTOS_DATABASE_USER=usuario
  EVENTOS_DATABASE_PASSWORD=contraseña
  ```

Las tablas las crea el servicio al arrancar (`src/main/resources/schema.sql`) si
no existen. Para volver a H2, deja `EVENTOS_DATABASE_URL=` vacía. Los tests
siempre usan H2 en memoria.

Al arrancar también se cargan datos de ejemplo (`src/main/resources/data.sql`):
3 festivales (Subsonic Belgium, Thailand y Brasil), sus pases (Day Pass y
Weekend Pass) y 3 entradas del cliente de prueba `cliente@subsonic.com`. Cada
tabla solo se rellena si está vacía, así que no se duplica nada al reiniciar.
Para empezar sin datos, borra `data.sql`.

## Configuración (.env)

| Variable | Descripción |
|---|---|
| `PORT` / `HOST` | Puerto y dirección (por defecto `127.0.0.1:8083`). No las dejes vacías. |
| `EVENTOS_DATABASE_URL` | URL JDBC de MySQL. Vacía = H2. |
| `EVENTOS_DATABASE_USER` / `EVENTOS_DATABASE_PASSWORD` | Credenciales de MySQL. |
| `USUARIO_URL` | URL base de Usuario (p. ej. `http://localhost:8081/api`). Valida los tokens con `GET /users`. |
| `ADMIN_TOKEN` | Token fijo de administrador, solo para desarrollo y pruebas. |
| `ARTISTAS_URL` | URL base de Artistas. Horarios y artistas de cada festival. |
| `ESPACIOS_URL` | URL base de Espacios. Servicios y proveedores de cada festival. |
| `REMOTE_TIMEOUT_MS` | Espera máxima de las llamadas a otros servicios (3000). |
| `CORS_ORIGINS` | Orígenes del frontend permitidos (por defecto `http://localhost:5173`). |

**Aviso:** si no se define ni `USUARIO_URL` ni `ADMIN_TOKEN`, cualquier Bearer
no vacío se acepta como administrador. Es solo para desarrollo local.

## Pruebas

```powershell
mvn test
```

Los tests usan H2 en memoria y sustituyen a Usuario, Artistas y Espacios por
mocks: no hace falta levantar nada.

## Estructura

```
src/main/java/es/subsonic/eventos/
├── EventosApplication.java   # Arranque
├── config/                   # Configuración (.env), base de datos (H2/MySQL), CORS
├── controllers/              # Endpoints REST y conversión de errores a {"mensaje"}
├── services/                 # Reglas de negocio
├── dao/                      # Interfaces DAO y sus implementaciones SQL (JdbcTemplate)
│   ├── FestivalDAO.java  → FestivalDAOSQL.java
│   ├── PaseDAO.java      → PaseDAOSQL.java
│   └── EntradaDAO.java   → EntradaDAOSQL.java
├── models/
│   ├── dto/                  # Esquemas de la especificación (lo que entra y sale por la API)
│   └── entities/             # Filas de la base de datos
├── clients/                  # Llamadas a Usuario, Artistas y Espacios
└── security/                 # Identificación del usuario a partir del token
src/main/resources/
├── application.properties
├── schema.sql                # Tablas (H2 y MySQL)
├── data.sql                  # Datos de ejemplo (solo en tablas vacías)
└── static/openapi.yaml       # Copia del contrato que muestra Swagger UI
```

Flujo de una petición: `controller` → `service` → `DAO` → base de datos.

## Comunicación con otros microservicios

| Operación | Llamada |
|---|---|
| Operaciones protegidas | Usuario `GET /users` (identidad y rol) |
| Festivales (horarios) | Artistas `GET /horarios` y `GET /artistas/{id}` |
| Crear/actualizar/eliminar festival con horarios | Artistas `POST`/`PUT`/`DELETE /horarios` |
| Servicios del festival | Espacios `GET /espacios?id_festival` y `GET /espacios/{id}/servicios` |
| Proveedores del festival | Espacios (espacios y alquileres) y Usuario `GET /users/proveedores` |

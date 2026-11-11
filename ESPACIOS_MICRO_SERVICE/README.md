# Microservicio de Espacios

Propietario de **espacios, sus servicios y las solicitudes de alquiler**.
Implementado con Spring Boot 3 y JdbcTemplate (patrón DAO). El contrato de la
API está en `OpenApi/ESPACIOS_MICROSERVICE.yaml`.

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

- API: http://localhost:8082/api (por ejemplo, http://localhost:8082/api/espacios)
- Documentación interactiva: http://localhost:8082/swagger-ui.html

Hay que lanzarlo desde la carpeta `ESPACIOS_MICRO_SERVICE`, porque ahí se leen
el `.env` y la base de datos H2 (`data/`).

## Base de datos: PostgreSQL o H2

El mismo código funciona con las dos; solo cambia el `.env`:

- **PostgreSQL**: arráncalo con Docker siguiendo `postgres/README.md` y pon su
  URL en el `.env`:

  ```
  ESPACIOS_DATABASE_URL=jdbc:postgresql://localhost:5432/espacios
  ESPACIOS_DATABASE_USER=espacios
  ESPACIOS_DATABASE_PASSWORD=contraseña
  ```

- **H2**: con `ESPACIOS_DATABASE_URL=` vacía, se crea sola en
  `data/espacios.mv.db`. No hay que instalar nada, útil para probar rápido.

Las tablas las crea el servicio al arrancar (`src/main/resources/schema.sql`) si
no existen. Los tests siempre usan H2 en memoria.

Al arrancar también se cargan datos de ejemplo (`src/main/resources/data.sql`):
4 espacios para alquilar y los 5 escenarios del cartel (ids 5 a 9, no se
alquilan) en los festivales 1, 2 y 3 de Eventos (Subsonic Belgium, Thailand y
Brasil), los servicios y una solicitud de alquiler pendiente del proveedor de
prueba `proveedor@subsonic.com`, guardado con su identificador de Usuario (`2`).
Cada tabla solo se rellena si está vacía, así
que no se duplica nada al reiniciar. Para empezar sin datos, borra `data.sql`.

## Configuración (.env)

| Variable | Descripción |
|---|---|
| `PORT` / `HOST` | Puerto y dirección (por defecto `127.0.0.1:8082`). No las dejes vacías. |
| `ESPACIOS_DATABASE_URL` | URL JDBC de PostgreSQL. Vacía = H2. |
| `ESPACIOS_DATABASE_USER` / `ESPACIOS_DATABASE_PASSWORD` | Credenciales de PostgreSQL. |
| `USUARIO_URL` | URL base de Usuario (p. ej. `http://localhost:8081/api`). Valida los tokens con `GET /users`. |
| `ADMIN_TOKEN` | Token fijo de administrador, solo para desarrollo y pruebas. |
| `EVENTOS_URL` | URL base de Eventos. Comprueba que los festivales existen. |
| `REMOTE_TIMEOUT_MS` | Espera máxima de las llamadas a otros servicios (3000). |
| `CORS_ORIGINS` | Orígenes del frontend permitidos (por defecto `http://localhost:5173`). |

**Aviso:** si no se define ni `USUARIO_URL` ni `ADMIN_TOKEN`, cualquier Bearer
no vacío se acepta como administrador. Es solo para desarrollo local.

## Pruebas

```powershell
mvn test
```

Los tests usan H2 en memoria y sustituyen a Usuario y Eventos por mocks: no
hace falta levantar nada.

## Estructura

```
src/main/java/es/subsonic/espacios/
├── EspaciosApplication.java  # Arranque
├── config/                   # Configuración (.env), base de datos (PostgreSQL/H2), CORS
├── controllers/              # Endpoints REST y conversión de errores a {"mensaje"}
├── services/                 # Reglas de negocio
├── dao/                      # Interfaces DAO y sus implementaciones SQL (JdbcTemplate)
│   ├── EspacioDAO.java   → EspacioDAOSQL.java
│   ├── ServicioDAO.java  → ServicioDAOSQL.java
│   └── AlquilerDAO.java  → AlquilerDAOSQL.java
├── models/
│   ├── dto/                  # Esquemas de la especificación (lo que entra y sale por la API)
│   └── entities/             # Filas de la base de datos
├── clients/                  # Llamadas a Usuario y Eventos
└── security/                 # Identificación del usuario a partir del token
src/main/resources/
├── application.properties
├── schema.sql                # Tablas (PostgreSQL y H2)
├── data.sql                  # Datos de ejemplo (solo en tablas vacías)
└── static/openapi.yaml       # Copia del contrato que muestra Swagger UI
postgres/README.md            # PostgreSQL con Docker
```

Flujo de una petición: `controller` → `service` → `DAO` → base de datos.

## Quién puede hacer qué

| Operación | Permiso |
|---|---|
| Buscar y ver espacios y sus servicios | Público |
| Crear, actualizar y eliminar espacios, añadir servicios | Administrador |
| Solicitar un alquiler | Proveedor (con su identificador de Usuario) o administrador |
| Ver alquileres de un espacio | Administrador (todos) o proveedor (los suyos) |
| Ver un alquiler o los de un proveedor | Ese proveedor (rol proveedor y su identificador) o administrador |
| Cambiar el estado de un alquiler | Administrador (cualquiera) o el proveedor (solo cancelar) |

## Comunicación con otros microservicios

| Operación | Llamada |
|---|---|
| Operaciones protegidas | Usuario `GET /users` (identidad y rol) |
| Buscar por festival, crear/actualizar espacio, solicitar alquiler | Eventos `GET /festivales/{id_festival}` |

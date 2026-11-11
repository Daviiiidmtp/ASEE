# Microservicio de Artistas

Implementación del contrato `ARTISTAS_MICROSERVICE.yaml` para artistas,
canciones y horarios (Flask + Connexion + SQLite). Las lecturas son públicas y
las operaciones de escritura requieren un token Bearer de administrador.

## Ejecución

Todos los comandos se ejecutan desde la carpeta `ARTISTA_MICRO_SERVICE`.

### 1. Crear el entorno virtual e instalar dependencias (solo la primera vez)

Windows (PowerShell):

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python -m openapi_server
```

Linux / macOS:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
python -m openapi_server
```

### 2. Configurar (solo la primera vez)

Copia la plantilla de configuración y edita los valores que necesites:

```powershell
copy .env.example .env
```

### 3. Arrancar el servicio

Con el entorno activado:

```powershell
python -m openapi_server
```

- `http://localhost:8080/api/ui/`
- `http://localhost:8080/api/openapi.json`

## Configuración (`.env`)

El servicio lee estas variables del archivo `.env` al arrancar (ver `.env.example`).
Si no existe `.env`, se usan los valores por defecto.

| Variable | Descripción |
|---|---|
| `ARTISTAS_DATABASE` | Ruta del fichero SQLite (por defecto `artistas.db`). |
| `ARTISTAS_DATABASE_URL` | Opcional. Base de datos SQL externa (MySQL, MariaDB, PostgreSQL); si está, se usa en lugar de SQLite. Ver [Base de datos externa](#base-de-datos-externa). |
| `USUARIO_URL` | URL base de Usuario (p. ej. `http://localhost:8081/api`). Si está definida, las escrituras validan el token con `GET /users` y exigen `rol == "admin"`. |
| `ADMIN_TOKEN` | Token fijo de administrador para desarrollo/tests. |
| `EVENTOS_URL` | Opcional. Si está definida, al registrar/actualizar un horario se comprueba `GET /festivales/{id}`. |
| `ESPACIOS_URL` | Opcional. Igual, con `GET /espacios/{id}`. |
| `HOST` / `PORT` | Dirección y puerto (por defecto `127.0.0.1:8080`). |
| `REMOTE_TIMEOUT` | Timeout en segundos de las llamadas a otros servicios (3). |
| `CORS_ORIGINS` | Orígenes del frontend que pueden llamar a la API, separados por comas (por defecto `http://localhost:5173`). |

**Aviso:** si no se define ni `USUARIO_URL` ni `ADMIN_TOKEN`, cualquier Bearer
no vacío se acepta como administrador. Es solo para desarrollo local.

## Base de datos externa

Por defecto se usa SQLite y no hay que configurar nada. Para usar una base de datos
SQL externa (MySQL, MariaDB o PostgreSQL), basta con cambiar el `.env`:

1. Crear la base de datos vacía (las tablas las crea el servicio al arrancar). En MySQL/MariaDB:
   `CREATE DATABASE artistas CHARACTER SET utf8mb4;`
2. Instalar el driver en el entorno virtual:
   - MySQL / MariaDB: `pip install PyMySQL`
   - PostgreSQL: `pip install "psycopg[binary]"`
3. Poner la URL en el `.env`:

```
ARTISTAS_DATABASE_URL=mysql+pymysql://usuario:contraseña@localhost:3306/artistas?charset=utf8mb4
ARTISTAS_DATABASE_URL=postgresql+psycopg://usuario:contraseña@localhost:5432/artistas
```

Para MySQL/MariaDB hay que dejar `?charset=utf8mb4` (tildes, eñes y emojis).
Para volver a SQLite, deja `ARTISTAS_DATABASE_URL=` vacía. Los datos no se copian de una base
a otra: `python scripts/poblar_bd.py` carga los datos de prueba en la que esté configurada.
Los tests siempre usan su propio SQLite.

## Persistencia

Los datos se guardan en SQLite. El fichero y las tablas se crean al arrancar
y los datos se conservan entre reinicios. Cada operación de escritura se
confirma en una transacción.

## Reglas de negocio

- Solo administradores pueden crear, modificar o borrar (401 sin token válido,
  403 si no es admin).
- No se puede registrar o mover una canción a un artista inexistente (404).
- No se puede registrar un horario para un artista inexistente (404); si están
  configuradas `EVENTOS_URL`/`ESPACIOS_URL`, tampoco para un festival o espacio
  inexistente (404).
- No se permiten dos horarios para el mismo artista, festival y espacio (400).
- Los datos mal formados devuelven 400 (campos obligatorios, tipos, listas de
  cadenas, identificadores enteros mayores que 0, `id_espacio` de texto como
  `espacio-001`, hora con formato `HH:MM`).
- Al eliminar un artista se eliminan sus canciones y horarios (`ON DELETE CASCADE`).

## Tests

Con el entorno activado:

```powershell
python -m pip install -r test-requirements.txt
python -m pytest openapi_server/test
```

## Docker

```powershell
docker build -t artistas .
docker run -p 8080:8080 -v artistas-data:/data -e ADMIN_TOKEN=secreto artistas
```

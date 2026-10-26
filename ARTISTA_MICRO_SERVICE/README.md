# Microservicio de Artistas

Implementación del contrato `ARTISTAS_MICROSERVICE.yaml` para artistas,
canciones y horarios (Flask + Connexion + SQLite). Las lecturas son públicas y
las operaciones de escritura requieren un token Bearer de administrador.

## Ejecución

Desde esta carpeta:

```powershell
python -m pip install -r requirements.txt
python -m openapi_server
```

- `http://localhost:8080/api/ui/`
- `http://localhost:8080/api/openapi.json`

## Configuración (variables de entorno)

| Variable | Descripción |
|---|---|
| `ARTISTAS_DATABASE` | Ruta del fichero SQLite (por defecto `artistas.db`). |
| `USUARIO_URL` | URL base de Usuario (p. ej. `http://localhost:8000/api`). Si está definida, las escrituras validan el token con `GET /users` y exigen `rol == "admin"`. |
| `ADMIN_TOKEN` | Token fijo de administrador para desarrollo/tests. |
| `EVENTOS_URL` | Opcional. Si está definida, al registrar/actualizar un horario se comprueba `GET /festivales/{id}`. |
| `ESPACIOS_URL` | Opcional. Igual, con `GET /espacios/{id}`. |
| `HOST` / `PORT` | Dirección y puerto (por defecto `0.0.0.0:8080`). |
| `REMOTE_TIMEOUT` | Timeout en segundos de las llamadas a otros servicios (3). |

**Aviso:** si no se define ni `USUARIO_URL` ni `ADMIN_TOKEN`, cualquier Bearer
no vacío se acepta como administrador. Es solo para desarrollo local.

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
  cadenas, identificadores enteros).
- Al eliminar un artista se eliminan sus canciones y horarios (`ON DELETE CASCADE`).

## Tests

```powershell
python -m pip install -r test-requirements.txt
python -m pytest openapi_server/test
```

## Docker

```powershell
docker build -t artistas .
docker run -p 8080:8080 -v artistas-data:/data -e ADMIN_TOKEN=secreto artistas
```

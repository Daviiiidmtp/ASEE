# Microservicio de Artistas

Implementación del contrato `ARTISTAS_MICROSERVICE.yaml` para artistas,
canciones y horarios. Las lecturas son públicas y las operaciones de escritura
requieren un token Bearer, tal y como define la especificación.

## Ejecución

Desde esta carpeta:

```powershell
python -m pip install -r requirements.txt
python -m openapi_server
```

La API queda disponible en:

- `http://localhost:8080/api/ui/`
- `http://localhost:8080/api/openapi.json`

## Persistencia

Los datos se guardan en SQLite en `artistas.db`. El archivo y las tablas se
crean automáticamente al arrancar el servicio. Se puede seleccionar otra
ubicación con `ARTISTAS_DATABASE`:

```powershell
$env:ARTISTAS_DATABASE = "C:\ruta\artistas-test.db"
python -m openapi_server
```

Se aplican las reglas definidas por el contrato:

- No se puede registrar una canción para un artista inexistente.
- No se puede registrar un horario para un artista inexistente.
- No se permiten dos horarios para el mismo artista, festival y espacio.
- Al eliminar un artista se eliminan sus canciones y horarios asociados.
- Las respuestas de error usan los códigos `400`, `401`, `403` y `404`.

## Docker

```powershell
docker build -t openapi_server .
docker run -p 8080:8080 openapi_server
```

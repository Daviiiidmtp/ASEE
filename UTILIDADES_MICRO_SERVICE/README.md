# Microservicio de Utilidades

Microservicio de Subsonic Festival responsable de las **estadísticas** y del **soporte**.
Implementado con **FastAPI** y **MongoDB** (pymongo) a partir de `openapi.yaml`.

## Puesta en marcha (local)

Requisitos: Python 3.10+ y MongoDB en `localhost:27017` (o `docker compose up mongo-utilidades`).

```bash
pip install -r requirements.txt
cp .env.example .env
python scripts/poblar_bd.py
cd src
python -m utilidades
```

Documentación interactiva: http://localhost:8085/docs

## Docker

```bash
cp .env.example .env
docker compose up --build
```

## Configuración (.env)

| Variable | Descripción |
|---|---|
| `PORT` / `HOST` | Puerto (8085) y dirección de escucha |
| `MONGO_URL` / `MONGO_DB` | Conexión a MongoDB y nombre de la base de datos |
| `USUARIO_URL` | Valida el token con `GET /users` de Usuario |
| `EVENTOS_URL`, `ARTISTAS_URL`, `ESPACIOS_URL` | Microservicios consultados para las estadísticas |
| `ADMIN_TOKEN` | Token fijo de administrador (desarrollo y pruebas) |
| `SERVICE_TOKEN` | Token con el que Utilidades consulta las entradas en Eventos para la estadística pública. Por defecto, `ADMIN_TOKEN`. Debe coincidir con el `ADMIN_TOKEN` de Eventos |
| `CORS_ORIGINS` | Orígenes permitidos para el frontend |

Si no se define `USUARIO_URL` ni `ADMIN_TOKEN`, se acepta cualquier token como administrador (solo desarrollo).
Si no se define la URL de un microservicio, sus datos cuentan como vacíos.

## Colecciones de MongoDB

| Colección | Contenido |
|---|---|
| `soporte` | Consultas de soporte (`id_consulta`, `usuario`, `estado_consulta`, `mensaje`, `categoria_contacto`, fechas) |
| `estadisticas` | Última foto de las métricas generales (`_id` = `total` o el `id_festival`) |
| `contadores` | Secuencia para generar `id_consulta` enteros |

## Endpoints

| Método | Ruta | Acceso | Consulta a |
|---|---|---|---|
| GET | `/api/estadisticas` | Admin | Eventos |
| GET | `/api/estadisticas/{id_estadistica}` | Admin | — |
| GET | `/api/estadisticas/festivales` | Público | Eventos, Artista |
| GET | `/api/estadisticas/administrativas` | Admin | Eventos, Espacios, Usuario |
| GET | `/api/estadisticas/eventos` | Admin | Eventos |
| GET | `/api/soporte` | Usuario (admin ve todas) | Usuario |
| POST | `/api/soporte` | Usuario | Usuario |
| GET | `/api/soporte/{id_consulta}` | Propietario o admin | Usuario |
| PUT | `/api/soporte/{id_consulta}` | Propietario o admin (solo admin cambia el estado) | — |

## Criterios de cálculo

| Métrica | Cálculo |
|---|---|
| Visitas | Entradas no canceladas |
| Ventas e ingresos | Suma de precios de las entradas no canceladas, redondeada a euros |
| Asistentes | Entradas no canceladas |
| Escenarios | Nombres de `stage` distintos en los horarios |
| Proveedores activos | Proveedores activos en Usuario con algún alquiler no cancelado en Espacios |
| Eventos registrados | Festivales de Eventos |

## Pruebas

```bash
pip install -r test-requirements.txt
python -m pytest tests
```

# Microservicio de Utilidades

Microservicio de Subsonic Festival responsable de las **estadísticas** y del **soporte**.
Implementado con **FastAPI** y **MongoDB** (pymongo) a partir de `openapi.yaml`.

## Puesta en marcha (local)

Requisitos: Python 3.10+ y MongoDB en `localhost:27017`.

```bash
pip install -r requirements.txt
cp .env.example .env
python scripts/poblar_bd.py
cd src
python -m utilidades
```

Documentación interactiva: http://localhost:8085/docs

## Docker

Utilidades se levanta junto con el resto de microservicios y su propio MongoDB (`utilidades-mongo`)
con el `docker-compose.yml` de la raíz del proyecto. Los pasos están en el `README.md` de la raíz.

## Configuración (.env)

| Variable | Descripción |
|---|---|
| `PORT` / `HOST` | Puerto (8085) y dirección de escucha |
| `MONGO_URL` / `MONGO_DB` | Conexión a MongoDB y nombre de la base de datos |
| `USUARIO_URL` | Valida el token con `GET /users` de Usuario |
| `EVENTOS_URL`, `ARTISTAS_URL` | Microservicios consultados para las estadísticas |
| `CORS_ORIGINS` | Orígenes permitidos para el frontend |

Todas las rutas protegidas validan el token de Firebase del usuario con `GET /users` de Usuario, así que `USUARIO_URL` es obligatoria: sin ella responden 503.
Ese mismo token es el que se reenvía a Eventos y Usuario para las estadísticas de administrador.
Si no se define la URL de un microservicio, sus datos cuentan como vacíos.

## Colecciones de MongoDB

| Colección | Contenido |
|---|---|
| `soporte` | Consultas de soporte (`id_consulta`, `usuario`, `estado_consulta`, `mensaje`, `categoria_contacto`, fechas) |
| `contadores` | Secuencia para generar `id_consulta` enteros |

## Endpoints

| Método | Ruta | Acceso | Consulta a |
|---|---|---|---|
| GET | `/api/estadisticas` | Admin | Eventos |
| GET | `/api/estadisticas/festivales` | Público | Eventos (`entradas_vendidas` de cada festival), Artista |
| GET | `/api/estadisticas/administrativas` | Admin | Eventos, Usuario |
| GET | `/api/estadisticas/eventos` | Admin | Eventos |
| GET | `/api/soporte` | Usuario (admin ve todas) | Usuario |
| POST | `/api/soporte` | Usuario (la consulta es suya y empieza `pendiente`) | Usuario |
| GET | `/api/soporte/{id_consulta}` | Propietario o admin | Usuario |
| PUT | `/api/soporte/{id_consulta}` | Admin (solo cambia el estado) | Usuario |

## Criterios de cálculo

| Métrica | Cálculo |
|---|---|
| Visitas | Entradas no canceladas |
| Ventas e ingresos | Suma de precios de las entradas no canceladas, redondeada a euros |
| Asistentes | Suma de `entradas_vendidas` de los festivales de Eventos (entradas no canceladas, dato público) |
| Escenarios | Nombres de `stage` distintos en los horarios |
| Proveedores activos | Proveedores con la cuenta activa y algún alquiler activo, según `GET /users/proveedores` de Usuario (que los consulta en Espacios) |
| Eventos registrados | Festivales de Eventos |

## Pruebas

```bash
pip install -r test-requirements.txt
python -m pytest tests
```

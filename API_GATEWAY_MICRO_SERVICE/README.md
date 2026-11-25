# API Gateway

Punto de entrada único de Subsonic Festival. Recibe todas las peticiones del frontend en el puerto **8000**
y las reenvía al microservicio que corresponde según la ruta. Implementado con **Java 17 y Spring Boot 3.3**,
sin dependencias adicionales (el reenvío usa el `HttpClient` de Java).

## Rutas

| Ruta | Microservicio |
|---|---|
| `/api/artistas`, `/api/canciones`, `/api/horarios` | Artista (8080) |
| `/api/users` | Usuario (8081) |
| `/api/espacios`, `/api/alquileres`, `/api/proveedores` | Espacios (8082) |
| `/api/festivales`, `/api/pases`, `/api/entradas` | Eventos (8083) |
| `/api/productos`, `/api/merchandising`, `/api/carrito` | Productos (8084) |
| `/api/estadisticas`, `/api/soporte` | Utilidades (8085) |

La ruta, la query, el método, el cuerpo y las cabeceras (incluido `Authorization`) se reenvían sin cambios.
Las rutas se configuran en `application.properties` (`gateway.servicios.*`); si un prefijo se asigna a dos
servicios, el gateway no arranca.

## Políticas centralizadas

| Política | Comportamiento |
|---|---|
| CORS | Solo los orígenes de `CORS_ORIGINS`. Las cabeceras CORS de los microservicios se descartan para no duplicarlas |
| Límite de peticiones | `LIMITE_PETICIONES` por segundo y por IP, con ráfagas de `LIMITE_RAFAGA`. Si se supera: `429` |
| Cabeceras de seguridad | `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy` |
| Tamaño del cuerpo | Máximo 10 MB (`413` si se supera) |
| Errores | Ruta desconocida `404`, servicio caído `503`, servicio sin respuesta en 30 s `504`, siempre como `{"mensaje": "..."}` |

## Puesta en marcha con Docker

El gateway forma parte del `docker-compose.yml` de la raíz (servicio `api-gateway`, puerto 8000). Se levanta junto con los
microservicios siguiendo el `README.md` de la raíz. Dentro de Docker reenvía a `http://artista:8080`, `http://usuario:8081`, etc.

## Usarlo desde el frontend

Pon `http://127.0.0.1:8000` en las seis variables `VITE_URL_MICRO_SERVICE_*_BASE` de `subsonicFestival/.env` y reinicia
`npm run dev`. El frontend ya llama a rutas `/api/...`, así que no hay que cambiar nada más.

La documentación de cada API (`/docs`, `/swagger-ui.html`, `/api/ui`) no pasa por el gateway: se consulta en el puerto de cada
microservicio.

## Puesta en marcha (local)

```powershell
copy .env.example .env
mvn spring-boot:run
```

- Estado del gateway: http://localhost:8000/health
- Estado de los microservicios: http://localhost:8000/health/servicios

## Configuración (.env)

| Variable | Descripción |
|---|---|
| `PORT` / `HOST` | Puerto (8000) y dirección de escucha |
| `ARTISTA_URL` … `UTILIDADES_URL` | URL base de cada microservicio, **sin** `/api` |
| `CORS_ORIGINS` | Orígenes del frontend permitidos |
| `LIMITE_PETICIONES` / `LIMITE_RAFAGA` | Límite de peticiones por IP |

## Pruebas

```powershell
mvn test
```

Los tests arrancan el gateway delante de seis microservicios simulados y comprueban el enrutado, el reenvío
de método, cuerpo y cabeceras, los errores 404/503, CORS, las cabeceras de seguridad y el límite de peticiones.

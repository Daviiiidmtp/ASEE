# PostgreSQL para Espacios (Docker)

Base de datos PostgreSQL 17 para el microservicio de Espacios, con la imagen
oficial de Docker Hub (https://hub.docker.com/_/postgres). No hace falta
construir nada: se arranca directamente la imagen `postgres:17`.

El contenedor se arranca con:

- la base de datos `espacios`;
- el usuario `espacios`.

Las tablas y los datos de ejemplo no se crean aquí: los crea Espacios al
arrancar (`src/main/resources/schema.sql` y `data.sql`).

## Requisitos

Docker Desktop instalado y arrancado.

## 1. Arrancar PostgreSQL (solo la primera vez)

> **Cambia la contraseña.** `espacios` es solo de ejemplo. Antes de ejecutar el
> comando, sustitúyela por la tuya en `POSTGRES_PASSWORD`.

```powershell
docker run -d --name espacios-postgres -p 5432:5432 -e POSTGRES_DB=espacios -e POSTGRES_USER=espacios -e POSTGRES_PASSWORD=espacios -v espacios-postgres-datos:/var/lib/postgresql/data postgres:17
```

La primera vez Docker descarga la imagen, así que tarda un poco más.

| Opción | Qué hace |
|---|---|
| `-d` | Lo arranca en segundo plano |
| `--name espacios-postgres` | Nombre del contenedor, para pararlo o arrancarlo después |
| `-p 5432:5432` | Puerto de tu ordenador : puerto del contenedor |
| `-e POSTGRES_DB=espacios` | Base de datos que se crea |
| `-e POSTGRES_USER=espacios` | Usuario que usa el microservicio (es el administrador de este PostgreSQL) |
| `-e POSTGRES_PASSWORD=espacios` | Contraseña de ese usuario (obligatoria) |
| `-v espacios-postgres-datos:/var/lib/postgresql/data` | Guarda los datos en un volumen para no perderlos al borrar el contenedor |
| `postgres:17` | Imagen oficial de PostgreSQL |

La contraseña solo se aplica la primera vez, cuando el volumen está vacío.
Para cambiarla después, mira [Empezar de cero](#empezar-de-cero).

Si ya tienes otro PostgreSQL usando el puerto 5432, usa `-p 5433:5432` y pon
5433 en la URL del `.env`.

## 2. Conectar Espacios

En el `.env` de `ESPACIOS_MICRO_SERVICE` (copia de `.env.example`):

```
ESPACIOS_DATABASE_URL=jdbc:postgresql://localhost:5432/espacios
ESPACIOS_DATABASE_USER=espacios
ESPACIOS_DATABASE_PASSWORD=espacios
```

Cambia `espacios` en `ESPACIOS_DATABASE_PASSWORD` por la contraseña que pusiste
en `POSTGRES_PASSWORD`. El `.env` no se sube a Git, así que tu contraseña no se
comparte. Después arranca Espacios: al iniciar crea las tablas y carga los
datos de ejemplo.

Para usar H2 en vez de PostgreSQL, deja `ESPACIOS_DATABASE_URL=` vacía.

## Comandos útiles

| Para… | Comando |
|---|---|
| Ver si está arrancado | `docker ps` |
| Ver el log (por ejemplo, si no arranca) | `docker logs espacios-postgres` |
| Pararlo | `docker stop espacios-postgres` |
| Volver a arrancarlo | `docker start espacios-postgres` |
| Entrar a PostgreSQL desde la terminal | `docker exec -it espacios-postgres psql -U espacios -d espacios` |

El `docker run` solo se hace la primera vez; después basta con `docker start`.

## Empezar de cero

Borra el contenedor y el volumen. **Se pierden todos los datos.** Úsalo también
si quieres cambiar la contraseña.

```powershell
docker rm -f espacios-postgres
docker volume rm espacios-postgres-datos
```

Después vuelve al paso 1.

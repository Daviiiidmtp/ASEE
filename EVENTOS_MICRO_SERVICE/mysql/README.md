# MySQL para Eventos (Docker)

Base de datos MySQL 8.4 para el microservicio de Eventos, con la imagen oficial
de Docker Hub (https://hub.docker.com/_/mysql). No hace falta construir nada:
se arranca directamente la imagen `mysql:8.4`.

El contenedor se arranca con:

- la base de datos `eventos`;
- el usuario `eventos`;
- la hora del servidor en UTC (Eventos guarda las fechas en UTC) y textos en UTF-8.

Las tablas y los datos de ejemplo no se crean aquí: los crea Eventos al arrancar
(`src/main/resources/schema.sql` y `data.sql`).

## Requisitos

Docker Desktop instalado y arrancado.

## 1. Arrancar MySQL (solo la primera vez)

> **Cambia las contraseñas.** `root` y `eventos` son solo de ejemplo. Antes de
> ejecutar el comando, sustitúyelas por las tuyas en `MYSQL_ROOT_PASSWORD`
> (administrador) y `MYSQL_PASSWORD` (usuario de Eventos).

```powershell
docker run -d --name eventos-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=eventos -e MYSQL_USER=eventos -e MYSQL_PASSWORD=eventos -v eventos-mysql-datos:/var/lib/mysql mysql:8.4 --character-set-server=utf8mb4 --collation-server=utf8mb4_0900_ai_ci --default-time-zone=+00:00
```

La primera vez Docker descarga la imagen, así que tarda un poco más.

| Opción | Qué hace |
|---|---|
| `-d` | Lo arranca en segundo plano |
| `--name eventos-mysql` | Nombre del contenedor, para pararlo o arrancarlo después |
| `-p 3306:3306` | Puerto de tu ordenador : puerto del contenedor |
| `-e MYSQL_ROOT_PASSWORD=root` | Contraseña del administrador `root` (obligatoria) |
| `-e MYSQL_DATABASE=eventos` | Base de datos que se crea |
| `-e MYSQL_USER=eventos` | Usuario que usa el microservicio |
| `-e MYSQL_PASSWORD=eventos` | Contraseña de ese usuario |
| `-v eventos-mysql-datos:/var/lib/mysql` | Guarda los datos en un volumen para no perderlos al borrar el contenedor |
| `mysql:8.4` | Imagen oficial de MySQL (8.4 es la versión LTS) |
| `--character-set-server=utf8mb4 --collation-server=utf8mb4_0900_ai_ci` | Textos en UTF-8 (tildes, ñ…) |
| `--default-time-zone=+00:00` | Hora del servidor en UTC |

Las contraseñas solo se aplican la primera vez, cuando el volumen está vacío.
Para cambiarlas después, mira [Empezar de cero](#empezar-de-cero).

Si ya tienes otro MySQL usando el puerto 3306, usa `-p 3307:3306` y pon 3307 en
la URL del `.env`.

## 2. Conectar Eventos

En el `.env` de `EVENTOS_MICRO_SERVICE` (copia de `.env.example`):

```
EVENTOS_DATABASE_URL=jdbc:mysql://localhost:3306/eventos
EVENTOS_DATABASE_USER=eventos
EVENTOS_DATABASE_PASSWORD=eventos
```

Cambia `eventos` en `EVENTOS_DATABASE_PASSWORD` por la contraseña que pusiste
en `MYSQL_PASSWORD`. El `.env` no se sube a Git, así que tu contraseña no se
comparte. Después
arranca Eventos: al iniciar crea las tablas y carga los datos de ejemplo.

Para volver a H2, deja `EVENTOS_DATABASE_URL=` vacía.

## Comandos útiles

| Para… | Comando |
|---|---|
| Ver si está arrancado | `docker ps` |
| Ver el log (por ejemplo, si no arranca) | `docker logs eventos-mysql` |
| Pararlo | `docker stop eventos-mysql` |
| Volver a arrancarlo | `docker start eventos-mysql` |
| Entrar a MySQL desde la terminal | `docker exec -it eventos-mysql mysql -u eventos -p eventos` |

El `docker run` solo se hace la primera vez; después basta con `docker start`.

## Empezar de cero

Borra el contenedor y el volumen. **Se pierden todos los datos.** Úsalo también
si quieres cambiar las contraseñas.

```powershell
docker rm -f eventos-mysql
docker volume rm eventos-mysql-datos
```

Después vuelve al paso 1.

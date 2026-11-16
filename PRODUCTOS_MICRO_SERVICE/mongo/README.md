# MongoDB para Productos (Docker)

Base de datos MongoDB 8.0 para el microservicio de Productos, con la imagen
oficial de Docker Hub (https://hub.docker.com/_/mongo). No hace falta construir
nada: se arranca directamente la imagen `mongo:8.0`.

La base de datos `productos` y sus colecciones no se crean aquí: MongoDB las
crea sola la primera vez que Productos guarda algo en ellas.

## Requisitos

Docker Desktop instalado y arrancado.

## 1. Arrancar MongoDB (solo la primera vez)

```powershell
docker run -d --name productos-mongo -p 127.0.0.1:27017:27017 -v productos-mongo-datos:/data/db mongo:8.0
```

La primera vez Docker descarga la imagen, así que tarda un poco más.

| Opción | Qué hace |
|---|---|
| `-d` | Lo arranca en segundo plano |
| `--name productos-mongo` | Nombre del contenedor, para pararlo o arrancarlo después |
| `-p 127.0.0.1:27017:27017` | Puerto de tu ordenador : puerto del contenedor. Con `127.0.0.1` solo se puede entrar desde tu propio ordenador |
| `-v productos-mongo-datos:/data/db` | Guarda los datos en un volumen para no perderlos al borrar el contenedor |
| `mongo:8.0` | Imagen oficial de MongoDB |

Este contenedor no tiene usuario ni contraseña: es solo para desarrollo en
local, y por eso el puerto no se publica fuera de tu ordenador.

Si ya tienes otro MongoDB usando el puerto 27017, usa `-p 127.0.0.1:27018:27017`
y pon 27018 en la URL del `.env`.

## 2. Conectar Productos

Con el `.env` de `PRODUCTOS_MICRO_SERVICE` tal cual (copia de `.env.example`)
no hay que tocar nada: si `PRODUCTOS_DATABASE_URL` está vacía se usa

```
mongodb://127.0.0.1:27017/productos
```

Al arrancar Productos (`npm run start:dev`) debe aparecer en la consola
`Conectado a la base de datos "productos"`.

## Comandos útiles

| Para… | Comando |
|---|---|
| Ver si está arrancado | `docker ps` |
| Ver el log (por ejemplo, si no arranca) | `docker logs productos-mongo` |
| Pararlo | `docker stop productos-mongo` |
| Volver a arrancarlo | `docker start productos-mongo` |
| Entrar a MongoDB desde la terminal | `docker exec -it productos-mongo mongosh productos` |

El `docker run` solo se hace la primera vez; después basta con `docker start`.

## Empezar de cero

Borra el contenedor y el volumen. **Se pierden todos los datos.**

```powershell
docker rm -f productos-mongo
docker volume rm productos-mongo-datos
```

Después vuelve al paso 1.

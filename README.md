# 🎵 Subsonic Festival - L3G1

![React](https://img.shields.io/badge/react_19-%2320232a.svg?style=for-the-badge&logo=react&logoColor=%2361DAFB)
![JavaScript](https://img.shields.io/badge/javascript-%23323330.svg?style=for-the-badge&logo=javascript&logoColor=%23F7DF1E)
![Vite](https://img.shields.io/badge/vite-%23646CFF.svg?style=for-the-badge&logo=vite&logoColor=white)
![React Router](https://img.shields.io/badge/React_Router-CA4245?style=for-the-badge&logo=react-router&logoColor=white)
![CSS3](https://img.shields.io/badge/css3-%231572B6.svg?style=for-the-badge&logo=css3&logoColor=white)
![FontAwesome](https://img.shields.io/badge/Font_Awesome-339AF0?style=for-the-badge&logo=fontawesome&logoColor=white)
![FastAPI](https://img.shields.io/badge/FastAPI-009688?style=for-the-badge&logo=fastapi&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![SQLite](https://img.shields.io/badge/sqlite-%2307405e.svg?style=for-the-badge&logo=sqlite&logoColor=white)
![Python](https://img.shields.io/badge/python-3670A0?style=for-the-badge&logo=python&logoColor=ffdd54)
![SQLAlchemy](https://img.shields.io/badge/SQLAlchemy-000000?style=for-the-badge&logo=sqlalchemy&logoColor=white)
![Pydantic](https://img.shields.io/badge/Pydantic-009688?style=for-the-badge&logo=pydantic&logoColor=white)
![Uvicorn](https://img.shields.io/badge/Uvicorn-FF4088?style=for-the-badge&logo=uvicorn&logoColor=white)
![Java](https://img.shields.io/badge/java_17-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![NestJS](https://img.shields.io/badge/NestJS-E0234E?style=for-the-badge&logo=nestjs&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-47A248?style=for-the-badge&logo=mongodb&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

> Proyecto de la asignatura Programación en Internet en el sexto semestre de *Ingeniería del Software en la Universidad de Extremadura, curso 2025 - 2026.*

Bienvenido al repositorio de **Subsonic Festival**, una plataforma web Full Stack para la gestión integral de un festival de música electrónica a nivel global.

**Incluye** venta de entradas, tienda de merchandising, perfiles de usuario (Cliente, Proveedor, Administrador), alquiler de espacios comerciales y gestión de artistas favoritos, con un panel de administración en tiempo real.

Este proyecto consiste en una **Single Page Application (SPA)** moderna utilizando **React** y **Vite** en el frontend, y un backend dividido en **6 microservicios** independientes (Artista, Usuario, Espacios, Eventos, Productos y Utilidades), cada uno con su propia API REST y su propia base de datos, más un **API Gateway** que sirve de punto de entrada único, con autenticación gestionada por **Firebase Authentication**.

---

## ✨ Características Principales

La aplicación ha sido diseñada para soportar cuatro perfiles de usuario interactivos:

* 👤 **Visitante:** Exploración de festivales, catálogo de merchandising, visualización de artistas y consulta del calendario.
* 🎫 **Cliente:** Compra de entradas y merchandising y gestión del perfil personal (datos personales, gestión de entradas y artistas favoritos).
* 🏪 **Proveedor:** Alquiler de espacios en festivales, gestión de alquileres, historial de eventos, gestión de cuenta (gestión de datos personales y de servicio, desactivar o eliminar la cuenta).
* ⚙️ **Administrador:** Dashboard avanzado de administración, estadísticas en tiempo real, creación y gestión de eventos, creación y gestión de espacios y moderación de usuarios y proveedores.

---

## 🛠️ Tecnologías Utilizadas

- **React 19**: Librería principal para la construcción de la interfaz de usuario (UI).
- **JavaScript (ES6+)**: Lenguaje base para toda la lógica de la aplicación, manejo de estado y rutas.
- **Vite**: Entorno de desarrollo ultrarrápido y empaquetador del proyecto.
- **React Router DOM**: Gestión de rutas para la navegación Single Page Application (SPA).
- **CSS3**: Estilos modulares y globales usando Flexbox y CSS Grid.
- **FontAwesome**: Sistema de iconografía vectorial para la interfaz.
- **React QR Code**: Generación de códigos QR para las entradas.
- **Firebase Authentication**: Sistema de autenticación seguro con soporte para Google Sign-In.
- **Firebase Admin SDK**: Verificación de los tokens en el microservicio de Usuario.

**Microservicios:**

| Microservicio | Tecnología | Base de datos |
|---|---|---|
| Artista | Python, Connexion (Flask), SQLAlchemy | SQLite |
| Usuario | Python, FastAPI, SQLAlchemy, Pydantic, Uvicorn | SQLite |
| Espacios | Java 17, Spring Boot, Spring JDBC | PostgreSQL |
| Eventos | Java 17, Spring Boot, Spring JDBC | MySQL |
| Productos | TypeScript, NestJS, Mongoose | MongoDB |
| Utilidades | Python, FastAPI, pymongo, Pydantic, Uvicorn | MongoDB |
| API Gateway | Java 17, Spring Boot (reenvío con el `HttpClient` de Java) | — |

- **OpenAPI**: Cada microservicio está definido por su especificación en la carpeta `OpenApi/`.
- **Docker y Docker Compose**: Levantan todos los microservicios y sus bases de datos con un solo comando.

---
## 🐳 Levantar todos los microservicios con Docker

Con un solo comando se levantan el frontend, el API Gateway, los 6 microservicios y sus bases de datos, todos conectados a la red `subsonic-net`.

### 📌 Requisitos

* **[Docker Desktop](https://www.docker.com/products/docker-desktop/)** abierto y en marcha (en Windows, con el motor WSL 2). Incluye `docker compose`.
* **[Node.js](https://nodejs.org/)** (versión LTS), solo si quieres arrancar el frontend sin Docker (`npm run dev`). Incluye **npm**.
* **[Git](https://git-scm.com/)**, para clonar el repositorio.
* No hace falta instalar Java, Maven, Python ni bases de datos: cada imagen compila y arranca su microservicio dentro de Docker.
* Tener libres estos puertos: `5173` (frontend), `8000` (API Gateway), `8080` a `8085` (microservicios), `3306`, `5432`, `27017` y `27018` (bases de datos).

### 🧩 Qué se levanta

| Microservicio | Puerto | Imagen (Dockerfile) | Base de datos (contenedor propio) |
|---|---|---|---|
| Artista | 8080 | `ARTISTA_MICRO_SERVICE/Dockerfile` (Python 3.12) | SQLite en el volumen `artista-datos` |
| Usuario | 8081 | `USUARIO_MICRO_SERVICE/Dockerfile` (Python 3.12) | SQLite en el volumen `usuario-datos` |
| Espacios | 8082 | `ESPACIOS_MICRO_SERVICE/Dockerfile` (Maven + Java 17) | PostgreSQL 17 (`espacios-postgres`, puerto 5432) |
| Eventos | 8083 | `EVENTOS_MICRO_SERVICE/Dockerfile` (Maven + Java 17) | MySQL 8.4 (`eventos-mysql`, puerto 3306) |
| Productos | 8084 | `PRODUCTOS_MICRO_SERVICE/Dockerfile` (Node 22) | MongoDB 8 (`productos-mongo`, puerto 27017) |
| Utilidades | 8085 | `UTILIDADES_MICRO_SERVICE/Dockerfile` (Python 3.12) | MongoDB 8 (`utilidades-mongo`, puerto 27018) |
| API Gateway | 8000 | `API_GATEWAY_MICRO_SERVICE/Dockerfile` (Maven + Java 17) | — (no guarda datos) |
| Frontend | 5173 | `subsonicFestival/Dockerfile` (Node 22, `npm run dev`) | — (llama al API Gateway) |

Todo está definido en `docker-compose.yml`, en la raíz del proyecto. Todos los contenedores están en la red propia `subsonic-net`. Dentro de Docker los microservicios se llaman entre sí por su nombre (`http://usuario:8081/api`...), sin pasar por el gateway. Los puertos de las bases de datos son para entrar con DBeaver o Compass. Todos (MySQL, PostgreSQL y los dos MongoDB) solo se abren en tu propio ordenador (`127.0.0.1`), no para el resto de la red.

### 📁 Archivos que tienes que preparar antes

| Archivo | ¿Obligatorio? | Cómo conseguirlo |
|---|---|---|
| `USUARIO_MICRO_SERVICE/firebase-claves.json` | **Sí** | Credenciales de la cuenta de servicio de Firebase. Copia el que viene en el `.zip` de la entrega, o descárgalo en la consola de Firebase (*Configuración del proyecto* → *Cuentas de servicio* → *Generar nueva clave privada*). La estructura es la de `firebase-claves.example.json`. No se sube a GitHub. |
| `.env` (en la raíz) | No | Copia de `.env.example`. Solo hace falta para cambiar contraseñas de las bases de datos, puertos, los emails de administrador (`ADMIN_EMAILS`) o los orígenes del frontend (`CORS_ORIGINS`). Si no existe, se usan los valores por defecto. |
| `subsonicFestival/.env` | No | Solo para arrancar el frontend sin Docker (`npm run dev`). Con Docker no se usa: las URLs del API Gateway (`http://127.0.0.1:8000`) se pasan desde `docker-compose.yml`. |

> Los `.env` que hay dentro de cada carpeta de microservicio **no se usan con Docker**: son para arrancarlos a mano. Con Docker, la configuración de cada contenedor está en `docker-compose.yml`.

### 🚀 Paso a paso

Todos los comandos se ejecutan en PowerShell desde la raíz del proyecto (la carpeta que contiene `docker-compose.yml`).

**1. Colocar las credenciales de Firebase.** Copia tu `firebase-claves.json` en la carpeta de Usuario (cambia la ruta de origen por la tuya):
```bash
Copy-Item C:\ruta\a\firebase-claves.json USUARIO_MICRO_SERVICE\firebase-claves.json
```
Comprueba que está (tiene que responder `True`):
```bash
Test-Path USUARIO_MICRO_SERVICE\firebase-claves.json
```

**2. (Opcional) Crear el `.env` de la raíz**, solo si quieres cambiar contraseñas o puertos:
```bash
Copy-Item .env.example .env
```

**3. Parar contenedores antiguos que usen los mismos puertos** (si no existen, dará un error que puedes ignorar):
```bash
docker stop eventos-mysql espacios-postgres productos-mongo
```

**4. Construir las imágenes y arrancar todo.** La primera vez tarda varios minutos (descarga las imágenes base y compila Maven y npm):
```bash
docker compose up -d --build
```

**5. Comprobar que todo está levantado.** Las bases de datos tienen que salir `healthy` y los microservicios, el API Gateway y el frontend `Up`:
```bash
docker compose ps
```

**6. Cargar los datos de prueba** (solo la primera vez y en este orden). Eventos, Espacios y Productos cargan sus datos de ejemplo solos al arrancar:
```bash
docker compose exec usuario python scripts/poblar_bd.py
docker compose exec artista python scripts/poblar_bd.py
docker compose exec utilidades python scripts/poblar_bd.py
```
El de Usuario tiene que ir antes de que nadie se registre desde la web: crea `cliente@subsonic.com` (id 1), `proveedor@subsonic.com` (id 2) y `admin@subsonic.com` (id 3), que son los ids que usan los datos de ejemplo de los demás microservicios. Para iniciar sesión con ellos, esas cuentas tienen que existir también en Firebase Authentication (contraseña `123456`).

**7. Abrir la web.** El contenedor `frontend` la arranca con `npm run dev` y todas sus peticiones pasan por el API Gateway:

✅ La web estará en **http://localhost:5173**

> Para desarrollar el frontend sin Docker, para su contenedor (`docker compose stop frontend`, que también usa el puerto 5173) y arráncalo a mano:
> ```bash
> cd subsonicFestival
> Copy-Item .env.example .env   # solo la primera vez
> npm install                   # solo la primera vez
> npm run dev
> ```

### 🚪 Usar el API Gateway desde el frontend

El API Gateway (`API_GATEWAY_MICRO_SERVICE`, puerto **8000**) es un punto de entrada único: recibe cualquier petición a `/api/...` y la reenvía al microservicio que toca según el primer segmento de la ruta (`/api/festivales/3` → Eventos). Además centraliza CORS, limita las peticiones por IP (`429` si se superan) y devuelve `503` si el microservicio está caído.

Con Docker el frontend ya pasa siempre por el gateway. Si lo arrancas a mano con `npm run dev`, para que todo pase por él pon la misma URL en las 6 variables de `subsonicFestival/.env` y reinicia `npm run dev`:
```bash
VITE_URL_MICRO_SERVICE_USUARIO_BASE=http://127.0.0.1:8000
VITE_URL_MICRO_SERVICE_ARTISTA_BASE=http://127.0.0.1:8000
VITE_URL_MICRO_SERVICE_EVENTOS_BASE=http://127.0.0.1:8000
VITE_URL_MICRO_SERVICE_ESPACIOS_BASE=http://127.0.0.1:8000
VITE_URL_MICRO_SERVICE_PRODUCTOS_BASE=http://127.0.0.1:8000
VITE_URL_MICRO_SERVICE_UTILIDADES_BASE=http://127.0.0.1:8000
```
No hace falta cambiar nada más: el frontend ya llama a rutas `/api/...` y el gateway sabe a qué microservicio va cada una. Las rutas y su configuración están en el `README.md` de `API_GATEWAY_MICRO_SERVICE`.

### 🔎 Comprobar que responde cada microservicio

| Microservicio | Prueba sin token | Documentación |
|---|---|---|
| Artista | http://127.0.0.1:8080/api/artistas | http://127.0.0.1:8080/api/ui |
| Usuario | — (todo requiere token) | http://127.0.0.1:8081/docs |
| Espacios | http://127.0.0.1:8082/api/espacios | http://127.0.0.1:8082/swagger-ui.html |
| Eventos | http://127.0.0.1:8083/api/festivales | http://127.0.0.1:8083/swagger-ui.html |
| Productos | http://127.0.0.1:8084/api/merchandising | — |
| Utilidades | http://127.0.0.1:8085/api/estadisticas/festivales | http://127.0.0.1:8085/docs |
| API Gateway | http://127.0.0.1:8000/health/servicios (estado de los 6) | — (la documentación se ve en cada microservicio) |

> Usa `127.0.0.1` en lugar de `localhost`: en Windows, `localhost` puede ir primero por IPv6 y no llegar a los contenedores.

### 🛠️ Comandos útiles

| Para | Comando |
|---|---|
| Ver los logs de un servicio | `docker compose logs -f eventos` |
| Parar todo (los datos se conservan) | `docker compose down` |
| Volver a arrancar | `docker compose up -d` |
| Reconstruir tras cambiar código | `docker compose up -d --build` |
| Reconstruir solo un microservicio | `docker compose up -d --build utilidades` |
| Parar y **borrar todos los datos** | `docker compose down -v` |

### ❗ Problemas frecuentes

* **`port is already allocated`**: otro programa o contenedor usa ese puerto. Páralo (paso 3) o cambia el puerto de la base de datos en el `.env` de la raíz (`EVENTOS_DB_PORT`, `ESPACIOS_DB_PORT`, `PRODUCTOS_DB_PORT`, `UTILIDADES_DB_PORT`).
* **Usuario no arranca o da error con Firebase**: falta `USUARIO_MICRO_SERVICE/firebase-claves.json`. Si no existía al hacer `docker compose up`, Docker crea en su lugar una carpeta con ese nombre: bórrala, copia el archivo y vuelve a ejecutar `docker compose up -d usuario`.
* **Eventos se reinicia sin parar con `Host '...' is not allowed to connect to this MySQL server`**: la primera inicialización de MySQL se cortó a medias. Borra solo su volumen y vuelve a levantarlo (se pierden solo los datos de Eventos, que se recargan solos):
  ```bash
  docker compose rm -sf eventos eventos-mysql
  docker volume rm subsonic_eventos-mysql-datos
  docker compose up -d eventos
  ```
* **Al iniciar sesión sale "Token inválido o caducado"**: suele ser el reloj de Windows desajustado. *Configuración* → *Hora e idioma* → *Fecha y hora* → *Sincronizar ahora*.
* **La web no carga datos de algún microservicio**: comprueba con `docker compose ps` que está `Up`, mira sus logs y revisa que `subsonicFestival/.env` tiene las 6 URLs.
* **El API Gateway responde `503` ("no está disponible")**: el microservicio de esa ruta está parado o todavía arrancando. Mira http://127.0.0.1:8000/health/servicios y los logs con `docker compose logs -f api-gateway`. Si responde `429`, se han hecho demasiadas peticiones seguidas: espera un segundo.

---

## 📂 Arquitectura del Proyecto

El proyecto está dividido en el **frontend**, **6 microservicios** independientes y un **API Gateway**. El frontend llama a cada microservicio por su URL, o a todos a través del gateway (puerto 8000), y los microservicios se comunican entre sí por HTTP (por ejemplo, todos validan el token con Usuario).

* **El FrontEnd** sigue una estructura modular basada en componentes, con una clara separación entre vistas (pages), componentes reutilizables y servicios que hacen las peticiones a cada microservicio.
* **Cada microservicio** está organizado en capas: controladores (endpoints), servicios (lógica de negocio), repositorios o DAO (acceso a la base de datos) y DTO. Cada uno tiene su propio `README.md` con sus detalles.

```text
ASEE/
├── ARTISTA_MICRO_SERVICE/         # Artistas, canciones y horarios (Python, puerto 8080)
├── USUARIO_MICRO_SERVICE/         # Autenticación, perfiles y roles (Python, puerto 8081)
├── ESPACIOS_MICRO_SERVICE/        # Espacios y alquileres de proveedores (Java, puerto 8082)
├── EVENTOS_MICRO_SERVICE/         # Festivales, pases y entradas (Java, puerto 8083)
├── PRODUCTOS_MICRO_SERVICE/       # Productos de merchandising (NestJS, puerto 8084)
├── UTILIDADES_MICRO_SERVICE/      # Estadísticas y soporte (Python, puerto 8085)
├── API_GATEWAY_MICRO_SERVICE/     # Punto de entrada único que reenvía a los 6 (Java, puerto 8000)
├── OpenApi/                       # Especificación OpenAPI de cada microservicio
│
├── subsonicFestival/              # FRONTEND REACT (JAVASCRIPT)
│   ├── public/                    # Assets estáticos directos e imágenes
│   ├── src/
│   │   ├── assets/                # Imágenes y recursos del bundle (vite)
│   │   ├── components/            # Componentes UI reutilizables (Co-location con CSS)
│   │   ├── context/               # Estado compartido (carrito)
│   │   ├── firebase/              # Configuración y servicios de Autenticación
│   │   │   ├── firebaseConfig.js  # Conexión principal con Google Firebase
│   │   │   └── userRoleService.js # Peticiones a Usuario y a las estadísticas de administrador
│   │   ├── pages/                 # Vistas principales de la aplicación (Rutas)
│   │   ├── services/              # Peticiones a cada microservicio y favoritos (localStorage)
│   │   ├── App.jsx                # Router principal de React
│   │   ├── main.jsx               # Punto de entrada de React
│   │   └── main.css               # Estilos globales y paleta de colores
│   ├── index.html                 # Esqueleto HTML principal
│   └── package.json               # Dependencias de npm y scripts
│
├── docker-compose.yml             # Levanta los 6 microservicios, el gateway y las bases de datos
├── .env.example                   # Configuración opcional de docker-compose
└── README.md                      # Documentación del proyecto
```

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

> Proyecto de la asignatura Programación en Internet en el sexto semestre de *Ingeniería del Software en la Universidad de Extremadura, curso 2025 - 2026.*

Bienvenido al repositorio de **Subsonic Festival**, una plataforma web Full Stack para la gestión integral de un festival de música electrónica a nivel global.

**Incluye** venta de entradas, tienda de merchandising, perfiles de usuario (Cliente, Proveedor, Administrador), alquiler de espacios comerciales y gestión de artistas favoritos, con un panel de administración en tiempo real.

Este proyecto consiste en una **Single Page Application (SPA)** moderna utilizando **React** y **Vite** en el frontend, y una API RESTful construida con **FastAPI** en el backend, con autenticación gestionada por **Firebase Authentication**.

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
- **Firebase Admin SDK**: Verificación de tokens y gestión de autenticación desde el backend.
- **FastAPI**: Framework backend para la creación de una API RESTful eficiente y escalable.
- **Python**: Lenguaje base del backend.
- **SQLAlchemy**: ORM utilizado para el acceso y gestión de la base de datos.
- **Pydantic**: Validación y serialización de datos mediante DTOs.
- **Uvicorn**: Servidor ASGI para ejecutar la API de FastAPI.
- **SQLite**: Base de datos ligera utilizada para el almacenamiento local del proyecto.

---
## 🚀 Instalación y Despliegue Local

### 📌 Requisitos Previos

Antes de ejecutar este proyecto, asegúrate de tener instalado en tu sistema lo siguiente:

* **[Node.js](https://nodejs.org/)** (Recomendado versión LTS): Entorno de ejecución necesario para instalar paquetes y correr el servidor de desarrollo frontend. Al instalar Node.js, también se instalará automáticamente **npm** (Node Package Manager).
* **[Python 3.10+](https://www.python.org/)**: Para el servidor backend y la base de datos.
* **[Git](https://git-scm.com/)**: Para poder clonar el repositorio en tu equipo.

### ⚠️ Nota importante para la corrección (Variables de Entorno y Firebase)

Por motivos de seguridad, los archivos de credenciales de Firebase y variables de entorno **no están incluidos en este repositorio**. 

Para poder ejecutar el backend y probar la autenticación, necesitas los archivos originales. 
Junto con la entrega en el Campus Virtual, se ha adjuntado un archivo `.zip` que contiene:
1. La documentación completa del proyecto (`L3-G1_Entrega 03.pdf`)
2. El archivo `.env`
3. El archivo `firebase-claves.json`

**Instrucciones:**
Por favor, coloca ambos archivos en la raíz de la carpeta `/backend` antes de ejecutar `python main.py`. Tienes los archivos `.example` en la carpeta como referencia de la estructura esperada.

### Pasos

#### 💻 Frontend 
Abre una segunda terminal, asegúrate de estar en la raíz del proyecto: 
```bash
# Navega a la carpeta del frontend
cd subsonicFestival

# Instalar las dependencias (solo la primera vez)
npm install

# Arrancar el servidor de desarrollo
npm run dev
```
✅ El Frontend estará disponible en: **http://localhost:5173**

---

## 🐳 Levantar todos los microservicios con Docker

Con un solo comando se levantan los 6 microservicios y sus bases de datos. El frontend se sigue arrancando aparte con `npm run dev`.

### 📌 Requisitos

* **[Docker Desktop](https://www.docker.com/products/docker-desktop/)** abierto y en marcha (en Windows, con el motor WSL 2). Incluye `docker compose`.
* **[Node.js](https://nodejs.org/)** (versión LTS), solo para el frontend.
* No hace falta instalar Java, Maven, Python ni bases de datos: cada imagen compila y arranca su microservicio dentro de Docker.
* Tener libres estos puertos: `8080` a `8085` (microservicios), `3306`, `5432`, `27017` y `27018` (bases de datos).

### 🧩 Qué se levanta

| Microservicio | Puerto | Imagen (Dockerfile) | Base de datos (contenedor propio) |
|---|---|---|---|
| Artista | 8080 | `ARTISTA_MICRO_SERVICE/Dockerfile` (Python 3.12) | SQLite en el volumen `artista-datos` |
| Usuario | 8081 | `USUARIO_MICRO_SERVICE/Dockerfile` (Python 3.12) | SQLite en el volumen `usuario-datos` |
| Espacios | 8082 | `ESPACIOS_MICRO_SERVICE/Dockerfile` (Maven + Java 17) | PostgreSQL 17 (`espacios-postgres`, puerto 5432) |
| Eventos | 8083 | `EVENTOS_MICRO_SERVICE/Dockerfile` (Maven + Java 17) | MySQL 8.4 (`eventos-mysql`, puerto 3306) |
| Productos | 8084 | `PRODUCTOS_MICRO_SERVICE/Dockerfile` (Node 22) | MongoDB 8 (`productos-mongo`, puerto 27017) |
| Utilidades | 8085 | `UTILIDADES_MICRO_SERVICE/Dockerfile` (Python 3.12) | MongoDB 8 (`utilidades-mongo`, puerto 27018) |

Todo está definido en `docker-compose.yml`, en la raíz del proyecto. Dentro de Docker los microservicios se llaman entre sí por su nombre (`http://usuario:8081/api`...). Los puertos de las bases de datos son para entrar con DBeaver o Compass. Los de MySQL, PostgreSQL y el MongoDB de Productos solo se abren en tu propio ordenador (`127.0.0.1`). El MongoDB de Utilidades se abre en el `27018` para toda la red, sin usuario ni contraseña.

### 📁 Archivos que tienes que preparar antes

| Archivo | ¿Obligatorio? | Cómo conseguirlo |
|---|---|---|
| `USUARIO_MICRO_SERVICE/firebase-claves.json` | **Sí** | Credenciales de la cuenta de servicio de Firebase. Copia el que viene en el `.zip` de la entrega, o descárgalo en la consola de Firebase (*Configuración del proyecto* → *Cuentas de servicio* → *Generar nueva clave privada*). La estructura es la de `firebase-claves.example.json`. No se sube a GitHub. |
| `.env` (en la raíz) | No | Copia de `.env.example`. Solo hace falta para cambiar contraseñas de las bases de datos, puertos, los emails de administrador (`ADMIN_EMAILS`) o los orígenes del frontend (`CORS_ORIGINS`). Si no existe, se usan los valores por defecto. |
| `subsonicFestival/.env` | **Sí** (para el frontend) | Copia de `subsonicFestival/.env.example`. Tiene las URLs de los 6 microservicios (`http://127.0.0.1:8080` a `8085`). |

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

**5. Comprobar que todo está levantado.** Las bases de datos tienen que salir `healthy` y los microservicios `Up`:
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

**7. Arrancar el frontend**, en otra terminal:
```bash
cd subsonicFestival
Copy-Item .env.example .env   # solo la primera vez
npm install                   # solo la primera vez
npm run dev
```
✅ La web estará en **http://localhost:5173**

### 🔎 Comprobar que responde cada microservicio

| Microservicio | Prueba sin token | Documentación |
|---|---|---|
| Artista | http://127.0.0.1:8080/api/artistas | http://127.0.0.1:8080/api/ui |
| Usuario | — (todo requiere token) | http://127.0.0.1:8081/docs |
| Espacios | http://127.0.0.1:8082/api/espacios | http://127.0.0.1:8082/swagger-ui.html |
| Eventos | http://127.0.0.1:8083/api/festivales | http://127.0.0.1:8083/swagger-ui.html |
| Productos | http://127.0.0.1:8084/api/merchandising | — |
| Utilidades | http://127.0.0.1:8085/api/estadisticas/festivales | http://127.0.0.1:8085/docs |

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

---

## 📂 Arquitectura del Proyecto

La arquitectura del proyecto está dividida en **dos bloques independientes** (Frontend y Backend).

* **El FrontEnd** sigue una estructura modular basada en componentes, con una clara separación entre vistas (pages) y componentes reutilizables.
* **El BackEnd** está organizado siguiendo los patrones de diseño MVC, DAO, DTO y Factory para una mejor organización y escalabilidad:

```text
SubsonicFestival_L3G1/
├── backend/                       # BACKEND FASTAPI (PYTHON)
│   ├── config/                    # Configuraciones generales
│   │   ├── cors_config.py         # Configuración de políticas CORS
│   │   └── database.py            # Conexión principal a SQLite (SQLAlchemy)
│   ├── controller/                # Endpoints y Rutas de la API (Endpoints)                  
│   ├── model/                     # Base de Datos y Transferencia
│   │   ├── dao/                   # Lógica de persistencia (Consultas BD)
│   │   ├── dto/                   # Objetos de Transferencia de Datos (Validación Pydantic)
│   │   ├── factory/               # Factory Method para inyección de DAOs
│   │   └── models.py              # Definición de Tablas SQLAlchemy (ORM)
│   ├── scripts/                   # Scripts de inicialización
│   │   └── poblar_bd.py           # Script para crear y rellenar tablas iniciales
│   ├── main.py                    # Punto de entrada de FastAPI
|   │   
│   └── README.md                  # Documentación del backend
│
├── subsonicFestival/              # FRONTEND REACT (JAVASCRIPT)
│   ├── public/                    # Assets estáticos directos e imágenes
│   ├── src/
│   │   ├── assets/                # Imágenes y recursos del bundle (vite)
│   │   ├── components/            # Componentes UI reutilizables (Co-location con CSS)    
│   │   ├── data/                  # Datos estáticos temporales (mock data)
│   │   ├── firebase/              # Configuración y servicios de Autenticación
│   │   │   ├── firebaseConfig.js  # Conexión principal con Google Firebase
│   │   │   └── userRoleService.js # Puente de peticiones FETCH al Backend
│   │   ├── pages/                 # Vistas principales de la aplicación (Rutas)
│   │   ├── App.jsx                # Router principal de React
│   │   ├── main.jsx               # Punto de entrada de React
│   │   └── main.css               # Estilos globales y paleta de colores
│   ├── index.html                 # Esqueleto HTML principal
│   └── package.json               # Dependencias de npm y scripts
│
└── README.md                      # Documentación del proyecto
```
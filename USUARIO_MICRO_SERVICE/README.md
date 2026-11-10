# Microservicio de Usuario

Microservicio de Subsonic Festival responsable de la autenticación, los perfiles y los roles.
Implementado con FastAPI, SQLAlchemy (SQLite) y Firebase Authentication. El contrato de la API está en `OpenApi/USUARIO_MICROSERVICE.yaml`.

## Puesta en marcha

Todos los comandos se ejecutan desde la carpeta `USUARIO_MICRO_SERVICE`.

### 1. Crear el entorno virtual e instalar dependencias (solo la primera vez)

Windows (PowerShell):

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
copy .env.example .env
```

Linux / macOS:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
cp .env.example .env
```

### 2. Arrancar el servicio

Con el entorno activado (la terminal muestra `(.venv)`):

```powershell
python -m uvicorn usuario.main:app --app-dir src --port 8081 --reload
```

Documentación interactiva: http://localhost:8081/docs

Para probar sin Firebase, poner `AUTH_DEV=1` en el `.env`: el token que se envía en
`Authorization: Bearer <token>` es directamente el email del usuario.

## Datos de prueba

Para tener un usuario de cada rol en la base de datos, con el entorno activado:

```powershell
python scripts/poblar_bd.py
```

| Email | Rol |
|---|---|
| `cliente@subsonic.com` | cliente |
| `proveedor@subsonic.com` | proveedor (`food-truck`) |
| `admin@subsonic.com` | admin |

Se puede ejecutar varias veces: no duplica los usuarios que ya existen.
Con `AUTH_DEV=1` se puede usar cualquiera de estos emails directamente como token.
Con Firebase real, las cuentas deben existir en Firebase con el mismo email.

## Configuración (.env)

| Variable | Descripción |
|---|---|
| `USUARIO_DATABASE_URL` | Base de datos (por defecto `usuarios.db` en la carpeta del servicio) |
| `FIREBASE_CREDENTIALS` | Ruta a `firebase-claves.json` (relativa a la carpeta del servicio) |
| `AUTH_DEV` | `1` para pruebas sin Firebase: el token es el propio email |
| `ADMIN_EMAILS` | Emails que se registran como administrador |
| `CORS_ORIGINS` | Orígenes permitidos para el frontend |
| `ESPACIOS_URL` | URL base del microservicio de Espacios (resumen de proveedores) |

## Docker

```bash
docker compose up --build
```

## Pruebas

Con el entorno activado:

```powershell
python -m pytest
o
python -m pytest tests -v 
```

Los tests usan su propia base de datos (`tests/test_usuarios.db`) y no necesitan Firebase.

## Estructura

```
src/usuario/
├── main.py                 # Crea la app FastAPI y registra los controladores
├── config.py               # Variables de entorno
├── database.py             # Motor SQLAlchemy y sesión por petición (get_db)
├── controllers/            # Rutas HTTP: reciben la petición y devuelven la respuesta
│   ├── usuario_controller.py
│   ├── administrador_controller.py
│   └── dependencias.py     # Construye los servicios con su repositorio
├── services/               # Lógica de negocio (roles, desactivar, validar perfil…)
│   ├── usuario_service.py
│   ├── administrador_service.py
│   ├── mappers.py          # Entidad de BD -> JSON de la especificación
│   └── errores.py          # Errores de negocio -> códigos HTTP
├── repositories/           # Único acceso a la base de datos
│   └── usuario_repository.py
├── models/
│   ├── entities/           # Tablas SQLAlchemy (UsuarioDB)
│   └── dto/                # DTO: uno por cada esquema de la especificación OpenAPI
├── security/
│   └── firebase_auth.py    # Validación del token de Firebase
└── clients/
    └── espacios_client.py  # Llamadas al microservicio de Espacios
```

Flujo de una petición: `controller` → `service` → `repository` → base de datos.

## Endpoints implementados

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/users` | Perfil del usuario del token |
| POST | `/api/users` | Registro con token |
| PUT | `/api/users` | Actualizar el perfil propio |
| DELETE | `/api/users` | Eliminar la cuenta propia |
| POST | `/api/users/disable` | Desactivar la cuenta propia |
| GET | `/api/users/all` | Listado de usuarios (admin) |
| PUT | `/api/users/{email}/rol` | Cambiar el rol de un usuario (admin) |
| GET | `/api/users/proveedores` | Resumen de proveedores (admin) |

## Comunicación con otros microservicios

| Sentido | Llamada | Tipo |
|---|---|---|
| Artista, Espacios, Eventos → Usuario | `GET /api/users` | Síncrona, consulta (validación de identidad y rol) |
| Usuario → Espacios | `GET /api/proveedores/{id_proveedor}/alquileres` | Síncrona, consulta |

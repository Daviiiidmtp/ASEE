# Microservicio de Usuario

Microservicio de Subsonic Festival responsable de la autenticación, los perfiles y los roles.
Implementado con FastAPI, SQLAlchemy (SQLite) y Firebase Authentication a partir de `openapi.yaml`.

## Puesta en marcha

```bash
pip install -r requirements.txt
cp .env.example .env
cd src
uvicorn openapi_server.main:app --port 8081 --reload
```

Documentación interactiva: http://localhost:8081/docs

## Configuración (.env)

| Variable | Descripción |
|---|---|
| `USUARIO_DATABASE_URL` | Base de datos (por defecto `usuarios.db` en la carpeta del servicio) |
| `FIREBASE_CREDENTIALS` | Ruta a `firebase-claves.json` (relativa a la carpeta del servicio) |
| `AUTH_DEV` | `1` para pruebas sin Firebase: el token es el propio email |
| `ADMIN_EMAILS` | Emails que se registran como administrador |
| `CORS_ORIGINS` | Orígenes permitidos para el frontend |

## Pruebas

```bash
python -m pytest tests
```

## Endpoints implementados

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/users` | Perfil del usuario del token |
| POST | `/api/users` | Registro con token |
| PUT | `/api/users` | Actualizar el perfil propio |
| DELETE | `/api/users` | Eliminar la cuenta propia |
| POST | `/api/users/disable` | Desactivar la cuenta propia |

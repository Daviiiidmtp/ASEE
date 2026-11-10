import json
import logging
import os
from functools import wraps

import flask
import requests

logger = logging.getLogger(__name__)

REMOTE_TIMEOUT = float(os.environ.get("REMOTE_TIMEOUT", "3"))


# --------------------------------------------------------------------------
# Serialización de filas
# --------------------------------------------------------------------------
def json_list(value):
    return json.dumps(value if isinstance(value, list) else [])


def from_json_list(value):
    try:
        parsed = json.loads(value or "[]")
        return parsed if isinstance(parsed, list) else []
    except (TypeError, ValueError):
        return []


def row_artist(row):
    return {
        "id_artista": row["id_artista"],
        "nombre": row["nombre"],
        "imgUrl": row["img_url"],
        "redes_sociales": from_json_list(row["redes_sociales"]),
        "genero_musical": from_json_list(row["genero_musical"]),
    }


def row_song(row):
    return {
        "id_cancion": row["id_cancion"],
        "titulo": row["titulo"],
        "videoId": row["video_id"],
        "url": row["url"],
        "id_artista": row["id_artista"],
    }


def row_schedule(row):
    return {
        "id_horario": row["id_horario"],
        "id_festival": row["id_festival"],
        "id_espacio": str(row["id_espacio"]),
        "id_artista": row["id_artista"],
        "stage": row["stage"],
        "hora": row["hora"],
    }


# --------------------------------------------------------------------------
# Autenticación / autorización (comunicación síncrona Artista -> Usuario)
# --------------------------------------------------------------------------
def _bearer_token():
    authorization = flask.request.headers.get("Authorization", "")
    if not authorization.startswith("Bearer "):
        return None
    return authorization[7:].strip() or None


def _check_admin_with_usuario(token):
    """GET /users en el microservicio de Usuario (contrato de Artista).

    Devuelve None si el token es de un administrador, o una respuesta de error.
    """
    base = os.environ["USUARIO_URL"].rstrip("/")
    try:
        response = requests.get(
            f"{base}/users",
            headers={"Authorization": f"Bearer {token}"},
            timeout=REMOTE_TIMEOUT,
        )
    except requests.RequestException:
        logger.exception("No se pudo contactar con el microservicio de Usuario")
        return {"mensaje": "Error interno del servidor"}, 500

    if response.status_code in (401, 404):
        return {"mensaje": "No autorizado"}, 401
    if response.status_code == 403:
        return {"mensaje": "Acceso denegado"}, 403
    if response.status_code != 200:
        logger.error("Usuario devolvió %s al validar el token", response.status_code)
        return {"mensaje": "Error interno del servidor"}, 500
    try:
        rol = response.json().get("rol")
    except (ValueError, AttributeError):
        return {"mensaje": "Error interno del servidor"}, 500
    if rol != "admin":
        return {"mensaje": "Acceso denegado"}, 403
    return None


def admin_required(function):
    """Solo administradores.

    - 401 si falta el token o Usuario lo rechaza.
    - 403 si el usuario existe pero su rol no es `admin`.
    Modos de validación (por orden):
      1. ADMIN_TOKEN: token fijo, útil en desarrollo y tests.
      2. USUARIO_URL: valida el token contra GET /users de Usuario.
      3. Ninguno configurado: se acepta cualquier Bearer no vacío (solo
         desarrollo local; se avisa en el log al arrancar).
    """

    @wraps(function)
    def wrapper(*args, **kwargs):
        token = _bearer_token()
        if not token:
            return {"mensaje": "No autorizado"}, 401

        admin_token = os.environ.get("ADMIN_TOKEN")
        if admin_token and token == admin_token:
            return function(*args, **kwargs)

        if os.environ.get("USUARIO_URL"):
            error = _check_admin_with_usuario(token)
            if error:
                return error
        elif admin_token:
            return {"mensaje": "Acceso denegado"}, 403

        return function(*args, **kwargs)

    return wrapper


def warn_if_auth_not_configured():
    if not os.environ.get("USUARIO_URL") and not os.environ.get("ADMIN_TOKEN"):
        logger.warning(
            "Ni USUARIO_URL ni ADMIN_TOKEN están definidos: cualquier token "
            "Bearer se acepta como administrador (solo para desarrollo)."
        )


# --------------------------------------------------------------------------
# Comprobaciones opcionales contra Eventos y Espacios
# --------------------------------------------------------------------------
def remote_exists(env_var, path):
    """True/False si el recurso existe en otro microservicio; None si la
    comprobación no está configurada. Lanza RemoteUnavailable si falla."""
    base = os.environ.get(env_var)
    if not base:
        return None
    try:
        response = requests.get(f"{base.rstrip('/')}{path}", timeout=REMOTE_TIMEOUT)
    except requests.RequestException as error:
        raise RemoteUnavailable(env_var) from error
    if response.status_code == 404:
        return False
    if response.status_code == 200:
        return True
    raise RemoteUnavailable(env_var)


class RemoteUnavailable(Exception):
    pass


# --------------------------------------------------------------------------
# Validación de entrada
# --------------------------------------------------------------------------
def is_int(value):
    return isinstance(value, int) and not isinstance(value, bool)


def is_text(value):
    return isinstance(value, str) and bool(value.strip())


def is_str_list(value):
    return isinstance(value, list) and all(isinstance(item, str) for item in value)


def require_fields(payload, required_fields):
    if not isinstance(payload, dict):
        return {"mensaje": "El cuerpo debe ser un objeto JSON"}, 400
    missing = [f for f in required_fields if payload.get(f) is None]
    if missing:
        return {"mensaje": "Faltan campos obligatorios: " + ", ".join(missing)}, 400
    return None


def close_connection(db):
    if db is not None:
        db.close()

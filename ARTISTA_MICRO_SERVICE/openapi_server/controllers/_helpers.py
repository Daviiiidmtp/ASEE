import json
from functools import wraps

import flask

from openapi_server.persistence import connection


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
        "id_espacio": row["id_espacio"],
        "id_artista": row["id_artista"],
        "stage": row["stage"],
        "hora": row["hora"],
    }


def admin_required(function):
    @wraps(function)
    def wrapper(*args, **kwargs):
        authorization = flask.request.headers.get("Authorization", "")
        if not authorization.startswith("Bearer ") or not authorization[7:].strip():
            return {"mensaje": "No autorizado"}, 401

        # The user service can provide the role when configured. In local
        # development, the explicit admin token keeps this service usable
        # without inventing authentication outside the contract.
        admin_token = flask.current_app.config.get("ADMIN_TOKEN")
        if admin_token and authorization[7:].strip() != admin_token:
            return {"mensaje": "Acceso denegado"}, 403
        return function(*args, **kwargs)

    return wrapper


def request_json(required_fields):
    payload = flask.request.get_json(silent=True)
    if not isinstance(payload, dict):
        return None, ({"mensaje": "El cuerpo debe ser un objeto JSON"}, 400)
    missing = [
        field for field in required_fields
        if field not in payload or payload[field] is None
    ]
    if missing:
        return None, ({"mensaje": "Faltan campos obligatorios: " + ", ".join(missing)}, 400)
    return payload, None


def close_connection(db):
    if db is not None:
        db.close()

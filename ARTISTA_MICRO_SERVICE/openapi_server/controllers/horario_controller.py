import logging
import re
import sqlite3
from urllib.parse import quote

from openapi_server.controllers._helpers import (
    RemoteUnavailable,
    admin_required,
    close_connection,
    is_int,
    is_text,
    remote_exists,
    require_fields,
    row_schedule,
)
from openapi_server.persistence import connection

logger = logging.getLogger(__name__)

REQUIRED = ["id_festival", "id_espacio", "id_artista", "stage", "hora"]
CONFLICT = "Ya existe un horario para ese artista, festival y espacio"
HORA = re.compile(r"^([01][0-9]|2[0-3]):[0-5][0-9]$")  # HH:MM, igual que la especificación


def obtener_horarios(id_festival=None, id_artista=None):
    db = connection()
    try:
        query = "SELECT * FROM horarios WHERE 1 = 1"
        values = []
        if id_festival is not None:
            query += " AND id_festival = ?"
            values.append(id_festival)
        if id_artista is not None:
            query += " AND id_artista = ?"
            values.append(id_artista)
        query += " ORDER BY id_horario"
        return [row_schedule(row) for row in db.execute(query, values)]
    finally:
        close_connection(db)


def obtener_horario_por_id(id_horario):
    db = connection()
    try:
        row = db.execute(
            "SELECT * FROM horarios WHERE id_horario = ?", (id_horario,)
        ).fetchone()
        return row_schedule(row) if row else ({"mensaje": "Horario no encontrado"}, 404)
    finally:
        close_connection(db)


def _validate_schedule(db, payload):
    """Primero formato (400), después existencia de recursos (404)."""
    error = require_fields(payload, REQUIRED)
    if error:
        return error
    if not all(is_int(payload[f]) and payload[f] >= 1 for f in ("id_festival", "id_artista")):
        return {"mensaje": "Los identificadores deben ser enteros mayores que 0"}, 400
    if not is_text(payload["id_espacio"]):
        return {"mensaje": "El id_espacio es obligatorio"}, 400
    if not is_text(payload["stage"]):
        return {"mensaje": "El stage es obligatorio"}, 400
    if not is_text(payload["hora"]) or not HORA.match(payload["hora"]):
        return {"mensaje": "La hora debe tener el formato HH:MM"}, 400

    if not db.execute(
        "SELECT 1 FROM artistas WHERE id_artista = ?", (payload["id_artista"],)
    ).fetchone():
        return {"mensaje": "Artista no encontrado"}, 404

    # Comprobaciones síncronas opcionales (solo si EVENTOS_URL / ESPACIOS_URL
    # están configuradas): Artista -> Eventos y Artista -> Espacios.
    try:
        if remote_exists("EVENTOS_URL", f"/festivales/{payload['id_festival']}") is False:
            return {"mensaje": "Festival no encontrado"}, 404
        if remote_exists("ESPACIOS_URL", f"/espacios/{quote(payload['id_espacio'], safe='')}") is False:
            return {"mensaje": "Espacio no encontrado"}, 404
    except RemoteUnavailable:
        logger.exception("Microservicio de Eventos/Espacios no disponible")
        return {"mensaje": "Error interno del servidor"}, 500
    return None


@admin_required
def registrar_horario(body):
    db = connection()
    try:
        error = _validate_schedule(db, body)
        if error:
            return error
        try:
            with db:
                cursor = db.execute(
                    """
                    INSERT INTO horarios
                        (id_festival, id_espacio, id_artista, stage, hora)
                    VALUES (?, ?, ?, ?, ?)
                    """,
                    (
                        body["id_festival"],
                        body["id_espacio"],
                        body["id_artista"],
                        body["stage"].strip(),
                        body["hora"].strip(),
                    ),
                )
        except sqlite3.IntegrityError:
            return {"mensaje": CONFLICT}, 400
        row = db.execute(
            "SELECT * FROM horarios WHERE id_horario = ?", (cursor.lastrowid,)
        ).fetchone()
        return row_schedule(row), 201
    finally:
        close_connection(db)


@admin_required
def actualizar_horario(id_horario, body):
    db = connection()
    try:
        if not db.execute(
            "SELECT 1 FROM horarios WHERE id_horario = ?", (id_horario,)
        ).fetchone():
            return {"mensaje": "Horario no encontrado"}, 404
        error = _validate_schedule(db, body)
        if error:
            return error
        try:
            with db:
                db.execute(
                    """
                    UPDATE horarios
                    SET id_festival = ?, id_espacio = ?, id_artista = ?,
                        stage = ?, hora = ?
                    WHERE id_horario = ?
                    """,
                    (
                        body["id_festival"],
                        body["id_espacio"],
                        body["id_artista"],
                        body["stage"].strip(),
                        body["hora"].strip(),
                        id_horario,
                    ),
                )
        except sqlite3.IntegrityError:
            return {"mensaje": CONFLICT}, 400
        row = db.execute(
            "SELECT * FROM horarios WHERE id_horario = ?", (id_horario,)
        ).fetchone()
        return row_schedule(row)
    finally:
        close_connection(db)


@admin_required
def eliminar_horario(id_horario):
    db = connection()
    try:
        with db:
            cursor = db.execute(
                "DELETE FROM horarios WHERE id_horario = ?", (id_horario,)
            )
        if cursor.rowcount == 0:
            return {"mensaje": "Horario no encontrado"}, 404
        return {"mensaje": "Horario eliminado correctamente"}
    finally:
        close_connection(db)

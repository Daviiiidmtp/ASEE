import sqlite3

from openapi_server.controllers._helpers import (
    admin_required,
    close_connection,
    request_json,
    row_schedule,
)
from openapi_server.persistence import connection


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
    if not db.execute(
        "SELECT 1 FROM artistas WHERE id_artista = ?", (payload["id_artista"],)
    ).fetchone():
        return {"mensaje": "Artista no encontrado"}, 404
    if any(not isinstance(payload.get(field), int) for field in ("id_festival", "id_espacio")):
        return {"mensaje": "Los identificadores deben ser enteros"}, 400
    if not isinstance(payload["stage"], str) or not payload["stage"].strip():
        return {"mensaje": "El stage es obligatorio"}, 400
    if not isinstance(payload["hora"], str) or not payload["hora"].strip():
        return {"mensaje": "La hora es obligatoria"}, 400
    return None


@admin_required
def registrar_horario(body):
    payload, error = request_json(
        ["id_festival", "id_espacio", "id_artista", "stage", "hora"]
    )
    if error:
        return error
    db = connection()
    try:
        validation_error = _validate_schedule(db, payload)
        if validation_error:
            return validation_error
        try:
            cursor = db.execute(
                """
                INSERT INTO horarios
                    (id_festival, id_espacio, id_artista, stage, hora)
                VALUES (?, ?, ?, ?, ?)
                """,
                (
                    payload["id_festival"],
                    payload["id_espacio"],
                    payload["id_artista"],
                    payload["stage"].strip(),
                    payload["hora"].strip(),
                ),
            )
            db.commit()
        except sqlite3.IntegrityError:
            return {"mensaje": "Ya existe un horario para esa combinación"}, 400
        row = db.execute(
            "SELECT * FROM horarios WHERE id_horario = ?", (cursor.lastrowid,)
        ).fetchone()
        return row_schedule(row), 201
    finally:
        close_connection(db)


@admin_required
def actualizar_horario(id_horario, body):
    payload, error = request_json(
        ["id_festival", "id_espacio", "id_artista", "stage", "hora"]
    )
    if error:
        return error
    db = connection()
    try:
        validation_error = _validate_schedule(db, payload)
        if validation_error:
            return validation_error
        try:
            cursor = db.execute(
                """
                UPDATE horarios
                SET id_festival = ?, id_espacio = ?, id_artista = ?, stage = ?, hora = ?
                WHERE id_horario = ?
                """,
                (
                    payload["id_festival"],
                    payload["id_espacio"],
                    payload["id_artista"],
                    payload["stage"].strip(),
                    payload["hora"].strip(),
                    id_horario,
                ),
            )
            if cursor.rowcount == 0:
                return {"mensaje": "Horario no encontrado"}, 404
            db.commit()
        except sqlite3.IntegrityError:
            return {"mensaje": "Ya existe un horario para esa combinación"}, 400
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
        cursor = db.execute(
            "DELETE FROM horarios WHERE id_horario = ?", (id_horario,)
        )
        if cursor.rowcount == 0:
            return {"mensaje": "Horario no encontrado"}, 404
        db.commit()
        return {"mensaje": "Horario eliminado correctamente"}
    finally:
        close_connection(db)

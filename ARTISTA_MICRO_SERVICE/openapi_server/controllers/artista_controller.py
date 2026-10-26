import sqlite3

from openapi_server.controllers._helpers import (
    admin_required,
    close_connection,
    json_list,
    request_json,
    row_artist,
)
from openapi_server.persistence import connection


def obtener_artistas():
    db = connection()
    try:
        return [row_artist(row) for row in db.execute(
            "SELECT * FROM artistas ORDER BY id_artista"
        )]
    finally:
        close_connection(db)


def obtener_artista_por_id(id_artista):
    db = connection()
    try:
        row = db.execute(
            "SELECT * FROM artistas WHERE id_artista = ?", (id_artista,)
        ).fetchone()
        return row_artist(row) if row else ({"mensaje": "Artista no encontrado"}, 404)
    finally:
        close_connection(db)


@admin_required
def registrar_artista(body):
    payload, error = request_json(["nombre"])
    if error:
        return error
    if not isinstance(payload["nombre"], str) or not payload["nombre"].strip():
        return {"mensaje": "El nombre es obligatorio"}, 400
    if not isinstance(payload.get("redes_sociales", []), list) or not isinstance(
        payload.get("genero_musical", []), list
    ):
        return {"mensaje": "Las listas del artista no son válidas"}, 400

    db = connection()
    try:
        cursor = db.execute(
            """
            INSERT INTO artistas (nombre, img_url, redes_sociales, genero_musical)
            VALUES (?, ?, ?, ?)
            """,
            (
                payload["nombre"].strip(),
                payload.get("imgUrl"),
                json_list(payload.get("redes_sociales", [])),
                json_list(payload.get("genero_musical", [])),
            ),
        )
        db.commit()
        return {"mensaje": "Artista registrado con éxito", "id_artista": cursor.lastrowid}, 201
    finally:
        close_connection(db)


@admin_required
def actualizar_artista(id_artista, body):
    payload, error = request_json(["nombre"])
    if error:
        return error
    if not isinstance(payload["nombre"], str) or not payload["nombre"].strip():
        return {"mensaje": "El nombre es obligatorio"}, 400
    db = connection()
    try:
        cursor = db.execute(
            """
            UPDATE artistas
            SET nombre = ?, img_url = ?, redes_sociales = ?, genero_musical = ?
            WHERE id_artista = ?
            """,
            (
                payload["nombre"].strip(),
                payload.get("imgUrl"),
                json_list(payload.get("redes_sociales", [])),
                json_list(payload.get("genero_musical", [])),
                id_artista,
            ),
        )
        if cursor.rowcount == 0:
            return {"mensaje": "Artista no encontrado"}, 404
        db.commit()
        return {"mensaje": "Artista actualizado con éxito"}
    finally:
        close_connection(db)


@admin_required
def eliminar_artista(id_artista):
    db = connection()
    try:
        cursor = db.execute("DELETE FROM artistas WHERE id_artista = ?", (id_artista,))
        if cursor.rowcount == 0:
            return {"mensaje": "Artista no encontrado"}, 404
        db.commit()
        return {"mensaje": "Artista eliminado correctamente"}
    finally:
        close_connection(db)

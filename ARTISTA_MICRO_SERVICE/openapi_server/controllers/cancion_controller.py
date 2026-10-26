from openapi_server.controllers._helpers import (
    admin_required,
    close_connection,
    is_int,
    is_text,
    require_fields,
    row_song,
)
from openapi_server.persistence import connection


def _validate_song(payload):
    error = require_fields(payload, ["titulo", "id_artista"])
    if error:
        return error
    if not is_text(payload["titulo"]):
        return {"mensaje": "El título es obligatorio"}, 400
    if not is_int(payload["id_artista"]):
        return {"mensaje": "id_artista debe ser un entero"}, 400
    for field in ("videoId", "url"):
        value = payload.get(field)
        if value is not None and not isinstance(value, str):
            return {"mensaje": f"{field} debe ser una cadena"}, 400
    return None


def _artist_exists(db, id_artista):
    return db.execute(
        "SELECT 1 FROM artistas WHERE id_artista = ?", (id_artista,)
    ).fetchone() is not None


def obtener_canciones():
    db = connection()
    try:
        return [row_song(row) for row in db.execute(
            "SELECT * FROM canciones ORDER BY id_cancion"
        )]
    finally:
        close_connection(db)


def obtener_cancion_por_id(id_cancion):
    db = connection()
    try:
        row = db.execute(
            "SELECT * FROM canciones WHERE id_cancion = ?", (id_cancion,)
        ).fetchone()
        return row_song(row) if row else ({"mensaje": "Canción no encontrada"}, 404)
    finally:
        close_connection(db)


def obtener_canciones_por_artista(id_artista):
    db = connection()
    try:
        if not _artist_exists(db, id_artista):
            return {"mensaje": "Artista no encontrado"}, 404
        return [row_song(row) for row in db.execute(
            "SELECT * FROM canciones WHERE id_artista = ? ORDER BY id_cancion",
            (id_artista,),
        )]
    finally:
        close_connection(db)


@admin_required
def registrar_cancion(body):
    error = _validate_song(body)
    if error:
        return error

    db = connection()
    try:
        if not _artist_exists(db, body["id_artista"]):
            return {"mensaje": "Artista no encontrado"}, 404
        with db:
            cursor = db.execute(
                """
                INSERT INTO canciones (titulo, video_id, url, id_artista)
                VALUES (?, ?, ?, ?)
                """,
                (
                    body["titulo"].strip(),
                    body.get("videoId"),
                    body.get("url"),
                    body["id_artista"],
                ),
            )
        row = db.execute(
            "SELECT * FROM canciones WHERE id_cancion = ?", (cursor.lastrowid,)
        ).fetchone()
        return row_song(row), 201
    finally:
        close_connection(db)


@admin_required
def actualizar_cancion(id_cancion, body):
    error = _validate_song(body)
    if error:
        return error

    db = connection()
    try:
        # Primero la canción (404 propio) y luego el artista destino.
        if not db.execute(
            "SELECT 1 FROM canciones WHERE id_cancion = ?", (id_cancion,)
        ).fetchone():
            return {"mensaje": "Canción no encontrada"}, 404
        if not _artist_exists(db, body["id_artista"]):
            return {"mensaje": "Artista no encontrado"}, 404
        with db:
            db.execute(
                """
                UPDATE canciones
                SET titulo = ?, video_id = ?, url = ?, id_artista = ?
                WHERE id_cancion = ?
                """,
                (
                    body["titulo"].strip(),
                    body.get("videoId"),
                    body.get("url"),
                    body["id_artista"],
                    id_cancion,
                ),
            )
        row = db.execute(
            "SELECT * FROM canciones WHERE id_cancion = ?", (id_cancion,)
        ).fetchone()
        return row_song(row)
    finally:
        close_connection(db)


@admin_required
def eliminar_cancion(id_cancion):
    db = connection()
    try:
        with db:
            cursor = db.execute(
                "DELETE FROM canciones WHERE id_cancion = ?", (id_cancion,)
            )
        if cursor.rowcount == 0:
            return {"mensaje": "Canción no encontrada"}, 404
        return {"mensaje": "Canción eliminada correctamente"}
    finally:
        close_connection(db)

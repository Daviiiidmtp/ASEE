from openapi_server.controllers._helpers import (
    admin_required,
    close_connection,
    request_json,
    row_song,
)
from openapi_server.persistence import connection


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
        if not db.execute(
            "SELECT 1 FROM artistas WHERE id_artista = ?", (id_artista,)
        ).fetchone():
            return {"mensaje": "Artista no encontrado"}, 404
        return [row_song(row) for row in db.execute(
            "SELECT * FROM canciones WHERE id_artista = ? ORDER BY id_cancion",
            (id_artista,),
        )]
    finally:
        close_connection(db)


@admin_required
def registrar_cancion(body):
    payload, error = request_json(["titulo", "id_artista"])
    if error:
        return error
    if not isinstance(payload["titulo"], str) or not payload["titulo"].strip():
        return {"mensaje": "El título es obligatorio"}, 400
    db = connection()
    try:
        if not db.execute(
            "SELECT 1 FROM artistas WHERE id_artista = ?", (payload["id_artista"],)
        ).fetchone():
            return {"mensaje": "Artista no encontrado"}, 404
        cursor = db.execute(
            """
            INSERT INTO canciones (titulo, video_id, url, id_artista)
            VALUES (?, ?, ?, ?)
            """,
            (
                payload["titulo"].strip(),
                payload.get("videoId"),
                payload.get("url"),
                payload["id_artista"],
            ),
        )
        db.commit()
        row = db.execute(
            "SELECT * FROM canciones WHERE id_cancion = ?", (cursor.lastrowid,)
        ).fetchone()
        return row_song(row), 201
    finally:
        close_connection(db)


@admin_required
def actualizar_cancion(id_cancion, body):
    payload, error = request_json(["titulo", "id_artista"])
    if error:
        return error
    if not isinstance(payload["titulo"], str) or not payload["titulo"].strip():
        return {"mensaje": "El título es obligatorio"}, 400
    db = connection()
    try:
        if not db.execute(
            "SELECT 1 FROM artistas WHERE id_artista = ?", (payload["id_artista"],)
        ).fetchone():
            return {"mensaje": "Artista no encontrado"}, 404
        cursor = db.execute(
            """
            UPDATE canciones
            SET titulo = ?, video_id = ?, url = ?, id_artista = ?
            WHERE id_cancion = ?
            """,
            (
                payload["titulo"].strip(),
                payload.get("videoId"),
                payload.get("url"),
                payload["id_artista"],
                id_cancion,
            ),
        )
        if cursor.rowcount == 0:
            return {"mensaje": "Canción no encontrada"}, 404
        db.commit()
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
        cursor = db.execute(
            "DELETE FROM canciones WHERE id_cancion = ?", (id_cancion,)
        )
        if cursor.rowcount == 0:
            return {"mensaje": "Canción no encontrada"}, 404
        db.commit()
        return {"mensaje": "Canción eliminada correctamente"}
    finally:
        close_connection(db)

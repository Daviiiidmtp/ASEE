from openapi_server.controllers._helpers import (
    admin_required,
    close_connection,
    is_str_list,
    is_text,
    json_list,
    require_fields,
    row_artist,
)
from openapi_server.persistence import connection


def _validate_artist(payload):
    error = require_fields(payload, ["nombre"])
    if error:
        return error
    if not is_text(payload["nombre"]):
        return {"mensaje": "El nombre es obligatorio"}, 400
    img_url = payload.get("imgUrl")
    if img_url is not None and not isinstance(img_url, str):
        return {"mensaje": "imgUrl debe ser una cadena"}, 400
    for field in ("redes_sociales", "genero_musical"):
        if not is_str_list(payload.get(field, [])):
            return {"mensaje": f"{field} debe ser una lista de cadenas"}, 400
    return None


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
    error = _validate_artist(body)
    if error:
        return error

    db = connection()
    try:
        with db:
            cursor = db.execute(
                """
                INSERT INTO artistas (nombre, img_url, redes_sociales, genero_musical)
                VALUES (?, ?, ?, ?)
                """,
                (
                    body["nombre"].strip(),
                    body.get("imgUrl"),
                    json_list(body.get("redes_sociales", [])),
                    json_list(body.get("genero_musical", [])),
                ),
            )
        return {
            "mensaje": "Artista registrado con éxito",
            "id_artista": cursor.lastrowid,
        }, 201
    finally:
        close_connection(db)


@admin_required
def actualizar_artista(id_artista, body):
    error = _validate_artist(body)
    if error:
        return error

    db = connection()
    try:
        with db:
            cursor = db.execute(
                """
                UPDATE artistas
                SET nombre = ?, img_url = ?, redes_sociales = ?, genero_musical = ?
                WHERE id_artista = ?
                """,
                (
                    body["nombre"].strip(),
                    body.get("imgUrl"),
                    json_list(body.get("redes_sociales", [])),
                    json_list(body.get("genero_musical", [])),
                    id_artista,
                ),
            )
        if cursor.rowcount == 0:
            return {"mensaje": "Artista no encontrado"}, 404
        return {"mensaje": "Artista actualizado con éxito"}
    finally:
        close_connection(db)


@admin_required
def eliminar_artista(id_artista):
    # ON DELETE CASCADE elimina también sus canciones y horarios.
    db = connection()
    try:
        with db:
            cursor = db.execute(
                "DELETE FROM artistas WHERE id_artista = ?", (id_artista,)
            )
        if cursor.rowcount == 0:
            return {"mensaje": "Artista no encontrado"}, 404
        return {"mensaje": "Artista eliminado correctamente"}
    finally:
        close_connection(db)

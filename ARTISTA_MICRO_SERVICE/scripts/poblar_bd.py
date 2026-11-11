"""
Pobla la base de datos del microservicio de Artistas con los artistas y canciones
de scripts/festival_music.json.

Ejecútalo desde la carpeta ARTISTA_MICRO_SERVICE, con el entorno virtual activado:

    python scripts/poblar_bd.py

Usa la misma base de datos que el servicio (ARTISTAS_DATABASE_URL o
ARTISTAS_DATABASE en el .env, o artistas.db por defecto). Se puede ejecutar varias veces: si un artista ya
existe (mismo id), no lo vuelve a crear ni duplica sus canciones.
"""

import html
import json
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RAIZ))

from dotenv import load_dotenv  # noqa: E402
from sqlalchemy import text  # noqa: E402

load_dotenv(RAIZ / ".env")

from openapi_server.database import crear_tablas, sesion  # noqa: E402
from openapi_server.models.entities import ArtistaDB, CancionDB  # noqa: E402
from openapi_server.repositories.artista_repository import ArtistaRepository  # noqa: E402
from openapi_server.repositories.cancion_repository import CancionRepository  # noqa: E402

DATOS = Path(__file__).resolve().parent / "festival_music.json"


def _texto(valor):
    """Quita las entidades HTML que trae el JSON (p. ej. "Above &amp; Beyond")."""
    return html.unescape(valor).strip() if valor else valor


def _ajustar_secuencia(db):
    """En PostgreSQL, insertar ids a mano no avanza el contador del id: se ajusta para que
    el siguiente artista que se cree por la API no choque con los del JSON."""
    if db.get_bind().dialect.name == "postgresql":
        db.execute(text(
            "SELECT setval(pg_get_serial_sequence('artistas', 'id_artista'), "
            "(SELECT MAX(id_artista) FROM artistas))"
        ))
        db.commit()


def poblar():
    artistas_json = json.loads(DATOS.read_text(encoding="utf-8"))
    crear_tablas()
    with sesion() as db:
        artistas = ArtistaRepository(db)
        canciones = CancionRepository(db)
        for datos in artistas_json:
            nombre = _texto(datos["nombre"])
            if artistas.existe(datos["id"]):
                print(f"[--] {nombre} ya existe (id {datos['id']})")
                continue

            artista = artistas.crear(ArtistaDB(
                id_artista=datos["id"],
                nombre=nombre,
                img_url=datos.get("img"),
                redes_sociales=[],
                # El JSON no trae género musical; se guardan sus etiquetas ("Festival", "Live").
                genero_musical=datos.get("tags", []),
            ))
            playlist = sorted(datos.get("playlist", []), key=lambda c: c.get("num", ""))
            for cancion in playlist:
                canciones.crear(CancionDB(
                    titulo=_texto(cancion["titulo"]),
                    video_id=cancion.get("videoId"),
                    url=cancion.get("url"),
                    id_artista=artista.id_artista,
                ))
            print(f"[OK] {nombre} creado (id {artista.id_artista}) con {len(playlist)} canciones")
        _ajustar_secuencia(db)


if __name__ == "__main__":
    poblar()

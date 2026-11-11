"""
Pobla la base de datos del microservicio de Artistas con los artistas y canciones
de scripts/festival_music.json, el resto de artistas del cartel y sus horarios en los festivales.

Ejecútalo desde la carpeta ARTISTA_MICRO_SERVICE, con el entorno virtual activado:

    python scripts/poblar_bd.py

Usa la misma base de datos que el servicio (ARTISTAS_DATABASE_URL o
ARTISTAS_DATABASE en el .env, o artistas.db por defecto). Se puede ejecutar varias veces: si un artista ya
existe (mismo id), no lo vuelve a crear ni duplica sus canciones, y un horario que ya existe
(mismo festival, espacio y artista) no se repite.
"""

import html
import json
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RAIZ))

from dotenv import load_dotenv  # noqa: E402
from sqlalchemy import select, text  # noqa: E402

load_dotenv(RAIZ / ".env")

from openapi_server.database import crear_tablas, sesion  # noqa: E402
from openapi_server.models.entities import ArtistaDB, CancionDB, HorarioDB  # noqa: E402
from openapi_server.repositories.artista_repository import ArtistaRepository  # noqa: E402
from openapi_server.repositories.cancion_repository import CancionRepository  # noqa: E402
from openapi_server.repositories.horario_repository import HorarioRepository  # noqa: E402

DATOS = Path(__file__).resolve().parent / "festival_music.json"

# Artistas del cartel que no están en festival_music.json. Se crean sin imagen ni canciones.
ARTISTAS_CARTEL = [
    # (id_artista, nombre)
    (6, "Hardwell"),
    (7, "Afrojack"),
    (8, "Steve Aoki"),
    (9, "Skrillex"),
    (10, "Diplo"),
    (11, "Alok"),
    (12, "Anitta"),
]

# Horarios del cartel de cada festival (sacados del poblar_bd.py del backend antiguo).
# La hora es la de inicio.
# - id_festival: el de Eventos (1 Subsonic Belgium, 2 Subsonic Thailand, 3 Subsonic Brasil).
# - id_espacio: el escenario en Espacios (5 Main Stage y 6 Trance Stage en Belgium,
#   7 Ocean Stage y 8 Jungle Stage en Thailand, 9 Carnival Stage en Brasil),
#   según el data.sql de Espacios.
HORARIOS = [
    # (id_festival, id_espacio, id_artista, stage, hora)
    (1, 5, 1, "Main Stage", "22:00"),      # Martin Garrix
    (1, 5, 2, "Main Stage", "00:00"),      # Tiësto
    (1, 5, 3, "Main Stage", "02:00"),      # David Guetta
    (1, 6, 4, "Trance Stage", "21:00"),    # Armin van Buuren
    (1, 6, 5, "Trance Stage", "23:00"),    # Above & Beyond
    (2, 7, 6, "Ocean Stage", "21:00"),     # Hardwell
    (2, 7, 7, "Ocean Stage", "23:00"),     # Afrojack
    (2, 7, 8, "Ocean Stage", "01:00"),     # Steve Aoki
    (2, 8, 9, "Jungle Stage", "22:00"),    # Skrillex
    (2, 8, 10, "Jungle Stage", "00:00"),   # Diplo
    (3, 9, 11, "Carnival Stage", "21:00"), # Alok
    (3, 9, 12, "Carnival Stage", "23:00"), # Anitta
    (3, 9, 3, "Carnival Stage", "01:00"),  # David Guetta
]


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
        _poblar_artistas_cartel(artistas)
        _ajustar_secuencia(db)
        _poblar_horarios(db, artistas)


def _poblar_artistas_cartel(artistas):
    for id_artista, nombre in ARTISTAS_CARTEL:
        if artistas.existe(id_artista):
            print(f"[--] {nombre} ya existe (id {id_artista})")
            continue
        artistas.crear(ArtistaDB(
            id_artista=id_artista,
            nombre=nombre,
            img_url=None,
            redes_sociales=[],
            genero_musical=["Festival"],
        ))
        print(f"[OK] {nombre} creado (id {id_artista}) sin canciones")


def _poblar_horarios(db, artistas):
    horarios = HorarioRepository(db)
    for id_festival, id_espacio, id_artista, stage, hora in HORARIOS:
        if not artistas.existe(id_artista):
            print(f"[--] Horario de {stage} {hora} sin crear: el artista {id_artista} no existe")
            continue
        existe = db.scalar(select(HorarioDB).where(
            HorarioDB.id_festival == id_festival,
            HorarioDB.id_espacio == id_espacio,
            HorarioDB.id_artista == id_artista,
        ))
        if existe:
            print(f"[--] Horario del artista {id_artista} en {stage} (festival {id_festival}) ya existe")
            continue
        horario = horarios.crear(HorarioDB(id_festival=id_festival, id_espacio=id_espacio,
                                           id_artista=id_artista, stage=stage, hora=hora))
        print(f"[OK] Horario {horario.id_horario}: artista {id_artista} en {stage} a las {hora}"
              f" (festival {id_festival})")


if __name__ == "__main__":
    poblar()

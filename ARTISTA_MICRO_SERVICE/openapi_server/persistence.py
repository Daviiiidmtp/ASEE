import os
import sqlite3
from contextlib import closing
from pathlib import Path


def database_path():
    """Ruta de la base de datos; se lee en cada llamada para poder cambiarla
    con ARTISTAS_DATABASE (por ejemplo en los tests o en Docker)."""
    return Path(
        os.environ.get(
            "ARTISTAS_DATABASE",
            Path(__file__).resolve().parents[1] / "artistas.db",
        )
    )


def connection():
    db = sqlite3.connect(database_path())
    db.row_factory = sqlite3.Row
    db.execute("PRAGMA foreign_keys = ON")
    return db


SCHEMA = """
CREATE TABLE IF NOT EXISTS artistas (
    id_artista INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    img_url TEXT,
    redes_sociales TEXT NOT NULL DEFAULT '[]',
    genero_musical TEXT NOT NULL DEFAULT '[]'
);

CREATE TABLE IF NOT EXISTS canciones (
    id_cancion INTEGER PRIMARY KEY AUTOINCREMENT,
    titulo TEXT NOT NULL,
    video_id TEXT,
    url TEXT,
    id_artista INTEGER NOT NULL,
    FOREIGN KEY (id_artista) REFERENCES artistas(id_artista)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS horarios (
    id_horario INTEGER PRIMARY KEY AUTOINCREMENT,
    id_festival INTEGER NOT NULL,
    id_espacio INTEGER NOT NULL,
    id_artista INTEGER NOT NULL,
    stage TEXT NOT NULL,
    hora TEXT NOT NULL,
    FOREIGN KEY (id_artista) REFERENCES artistas(id_artista)
        ON DELETE CASCADE,
    UNIQUE (id_festival, id_espacio, id_artista)
);

CREATE INDEX IF NOT EXISTS idx_canciones_artista ON canciones(id_artista);
CREATE INDEX IF NOT EXISTS idx_horarios_artista ON horarios(id_artista);
CREATE INDEX IF NOT EXISTS idx_horarios_festival ON horarios(id_festival);
"""


def initialize_database():
    path = database_path()
    path.parent.mkdir(parents=True, exist_ok=True)
    # `with sqlite3.connect()` solo gestiona la transacción y NO cierra la
    # conexión; closing() sí la cierra.
    with closing(connection()) as db:
        with db:
            db.executescript(SCHEMA)


initialize_database()

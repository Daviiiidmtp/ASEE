import os
import sqlite3
from pathlib import Path


DATABASE_PATH = Path(
    os.environ.get(
        "ARTISTAS_DATABASE",
        Path(__file__).resolve().parents[1] / "artistas.db",
    )
)


def connection():
    db = sqlite3.connect(DATABASE_PATH)
    db.row_factory = sqlite3.Row
    db.execute("PRAGMA foreign_keys = ON")
    return db


def initialize_database():
    DATABASE_PATH.parent.mkdir(parents=True, exist_ok=True)
    with connection() as db:
        db.executescript(
            """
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
            """
        )


initialize_database()

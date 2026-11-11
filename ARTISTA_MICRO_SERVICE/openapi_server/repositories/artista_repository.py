from sqlalchemy import select
from sqlalchemy.orm import Session

from openapi_server.models.entities import ArtistaDB


class ArtistaRepository:
    """Único punto de acceso a la tabla `artistas`."""

    def __init__(self, db: Session):
        self.db = db

    def listar(self):
        return self.db.scalars(select(ArtistaDB).order_by(ArtistaDB.id_artista)).all()

    def buscar(self, id_artista):
        return self.db.get(ArtistaDB, id_artista)

    def existe(self, id_artista):
        return self.buscar(id_artista) is not None

    def crear(self, artista: ArtistaDB):
        self.db.add(artista)
        return self.guardar(artista)

    def guardar(self, artista: ArtistaDB):
        self.db.commit()
        self.db.refresh(artista)
        return artista

    def eliminar(self, artista: ArtistaDB):
        # Sus canciones y horarios los borra la base de datos (ON DELETE CASCADE).
        self.db.delete(artista)
        self.db.commit()

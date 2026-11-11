from sqlalchemy import select
from sqlalchemy.orm import Session

from openapi_server.models.entities import CancionDB


class CancionRepository:
    """Único punto de acceso a la tabla `canciones`."""

    def __init__(self, db: Session):
        self.db = db

    def listar(self):
        return self.db.scalars(select(CancionDB).order_by(CancionDB.id_cancion)).all()

    def listar_por_artista(self, id_artista):
        return self.db.scalars(
            select(CancionDB)
            .where(CancionDB.id_artista == id_artista)
            .order_by(CancionDB.id_cancion)
        ).all()

    def buscar(self, id_cancion):
        return self.db.get(CancionDB, id_cancion)

    def crear(self, cancion: CancionDB):
        self.db.add(cancion)
        return self.guardar(cancion)

    def guardar(self, cancion: CancionDB):
        self.db.commit()
        self.db.refresh(cancion)
        return cancion

    def eliminar(self, cancion: CancionDB):
        self.db.delete(cancion)
        self.db.commit()

from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from openapi_server.models.entities import HorarioDB


class HorarioDuplicado(Exception):
    """Ya hay un horario con el mismo festival, espacio y artista."""


class HorarioRepository:
    """Único punto de acceso a la tabla `horarios`."""

    def __init__(self, db: Session):
        self.db = db

    def listar(self, id_festival=None, id_artista=None):
        consulta = select(HorarioDB)
        if id_festival is not None:
            consulta = consulta.where(HorarioDB.id_festival == id_festival)
        if id_artista is not None:
            consulta = consulta.where(HorarioDB.id_artista == id_artista)
        return self.db.scalars(consulta.order_by(HorarioDB.id_horario)).all()

    def buscar(self, id_horario):
        return self.db.get(HorarioDB, id_horario)

    def crear(self, horario: HorarioDB):
        self.db.add(horario)
        return self.guardar(horario)

    def guardar(self, horario: HorarioDB):
        try:
            self.db.commit()
        except IntegrityError as error:
            self.db.rollback()
            raise HorarioDuplicado() from error
        self.db.refresh(horario)
        return horario

    def eliminar(self, horario: HorarioDB):
        self.db.delete(horario)
        self.db.commit()

from sqlalchemy import select
from sqlalchemy.orm import Session

from usuario.models.entities import UsuarioDB


class UsuarioRepository:
    """Único punto de acceso a la tabla `usuarios`."""

    def __init__(self, db: Session):
        self.db = db

    def buscar_por_email(self, email):
        return self.db.scalar(select(UsuarioDB).where(UsuarioDB.email == email.lower()))

    def listar_todos(self):
        return self.db.scalars(select(UsuarioDB).order_by(UsuarioDB.id)).all()

    def listar_por_rol(self, rol):
        return self.db.scalars(
            select(UsuarioDB).where(UsuarioDB.rol == rol).order_by(UsuarioDB.id)
        ).all()

    def crear(self, usuario: UsuarioDB):
        self.db.add(usuario)
        return self.guardar(usuario)

    def guardar(self, usuario: UsuarioDB):
        self.db.commit()
        self.db.refresh(usuario)
        return usuario

    def eliminar(self, usuario: UsuarioDB):
        self.db.delete(usuario)
        self.db.commit()

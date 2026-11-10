from fastapi import Depends
from sqlalchemy.orm import Session

from usuario.database import get_db
from usuario.repositories.usuario_repository import UsuarioRepository
from usuario.services.administrador_service import AdministradorService
from usuario.services.usuario_service import UsuarioService


def get_usuario_service(db: Session = Depends(get_db)) -> UsuarioService:
    return UsuarioService(UsuarioRepository(db))


def get_administrador_service(db: Session = Depends(get_db)) -> AdministradorService:
    return AdministradorService(UsuarioRepository(db))

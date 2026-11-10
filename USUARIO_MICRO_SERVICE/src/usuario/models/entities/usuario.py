from typing import Optional

from sqlalchemy import Boolean, String, Text
from sqlalchemy.orm import Mapped, mapped_column

from usuario.database import Base


class UsuarioDB(Base):
    """Tabla `usuarios`: perfil local de cada cuenta de Firebase."""

    __tablename__ = "usuarios"

    id: Mapped[int] = mapped_column(primary_key=True, autoincrement=True)
    uid: Mapped[Optional[str]] = mapped_column(String(128), unique=True)
    nombre: Mapped[str] = mapped_column(String(100))
    apellidos: Mapped[str] = mapped_column(String(255))
    email: Mapped[str] = mapped_column(String(255), unique=True, index=True)
    telefono: Mapped[Optional[str]] = mapped_column(String(20))
    direccion: Mapped[Optional[str]] = mapped_column(String(255))
    rol: Mapped[str] = mapped_column(String(20), default="cliente")
    activo: Mapped[bool] = mapped_column(Boolean, default=True)
    tipo_servicio: Mapped[Optional[str]] = mapped_column(String(100))
    descripcion_servicio: Mapped[Optional[str]] = mapped_column(Text)

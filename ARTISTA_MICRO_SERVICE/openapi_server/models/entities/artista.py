from typing import List, Optional

from sqlalchemy import JSON, Text
from sqlalchemy.orm import Mapped, mapped_column

from openapi_server.database import Base


class ArtistaDB(Base):
    """Tabla `artistas`."""

    __tablename__ = "artistas"

    id_artista: Mapped[int] = mapped_column(primary_key=True, autoincrement=True)
    nombre: Mapped[str] = mapped_column(Text)
    img_url: Mapped[Optional[str]] = mapped_column(Text)
    # Listas guardadas como texto JSON en la base de datos.
    redes_sociales: Mapped[List[str]] = mapped_column(JSON, default=list, server_default="[]")
    genero_musical: Mapped[List[str]] = mapped_column(JSON, default=list, server_default="[]")

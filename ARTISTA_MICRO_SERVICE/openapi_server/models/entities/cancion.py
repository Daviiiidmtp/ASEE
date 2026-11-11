from typing import Optional

from sqlalchemy import ForeignKey, Text
from sqlalchemy.orm import Mapped, mapped_column

from openapi_server.database import Base


class CancionDB(Base):
    """Tabla `canciones`. Se borran solas al borrar su artista (ON DELETE CASCADE)."""

    __tablename__ = "canciones"

    id_cancion: Mapped[int] = mapped_column(primary_key=True, autoincrement=True)
    titulo: Mapped[str] = mapped_column(Text)
    video_id: Mapped[Optional[str]] = mapped_column(Text)
    url: Mapped[Optional[str]] = mapped_column(Text)
    id_artista: Mapped[int] = mapped_column(
        ForeignKey("artistas.id_artista", ondelete="CASCADE"),
        index=True,
    )

from sqlalchemy import ForeignKey, String, Text, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column

from openapi_server.database import Base


class HorarioDB(Base):
    """Tabla `horarios`. Un artista solo actúa una vez por festival y espacio."""

    __tablename__ = "horarios"
    __table_args__ = (UniqueConstraint("id_festival", "id_espacio", "id_artista"),)

    id_horario: Mapped[int] = mapped_column(primary_key=True, autoincrement=True)
    id_festival: Mapped[int] = mapped_column(index=True)  # pertenece a Eventos
    id_espacio: Mapped[int] = mapped_column()  # pertenece a Espacios
    id_artista: Mapped[int] = mapped_column(
        ForeignKey("artistas.id_artista", ondelete="CASCADE"),
        index=True,
    )
    stage: Mapped[str] = mapped_column(Text)
    hora: Mapped[str] = mapped_column(String(5))  # HH:MM

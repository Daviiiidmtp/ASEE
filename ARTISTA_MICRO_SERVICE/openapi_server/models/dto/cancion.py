from dataclasses import asdict, dataclass
from typing import Optional


@dataclass
class Cancion:
    """Esquema Cancion (respuesta)."""

    id_cancion: int
    titulo: str
    id_artista: int
    videoId: Optional[str] = None
    url: Optional[str] = None

    def to_dict(self):
        return asdict(self)

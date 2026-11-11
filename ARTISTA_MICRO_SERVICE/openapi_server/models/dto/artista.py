from dataclasses import asdict, dataclass, field
from typing import List, Optional


@dataclass
class Artista:
    """Esquema Artista (respuesta)."""

    id_artista: int
    nombre: str
    imgUrl: Optional[str] = None
    redes_sociales: List[str] = field(default_factory=list)
    genero_musical: List[str] = field(default_factory=list)

    def to_dict(self):
        return asdict(self)

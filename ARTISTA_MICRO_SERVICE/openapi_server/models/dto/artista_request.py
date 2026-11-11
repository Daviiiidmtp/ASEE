from dataclasses import dataclass, field
from typing import List, Optional


@dataclass
class ArtistaRequest:
    """Esquema ArtistaRequest (cuerpo de POST y PUT /artistas)."""

    nombre: str
    imgUrl: Optional[str] = None
    redes_sociales: List[str] = field(default_factory=list)
    genero_musical: List[str] = field(default_factory=list)

    @classmethod
    def from_dict(cls, body):
        return cls(
            nombre=body["nombre"].strip(),
            imgUrl=body.get("imgUrl"),
            redes_sociales=body.get("redes_sociales") or [],
            genero_musical=body.get("genero_musical") or [],
        )

from dataclasses import dataclass
from typing import Optional


@dataclass
class CancionRequest:
    """Esquema CancionRequest (cuerpo de POST y PUT /canciones)."""

    titulo: str
    id_artista: int
    videoId: Optional[str] = None
    url: Optional[str] = None

    @classmethod
    def from_dict(cls, body):
        return cls(
            titulo=body["titulo"].strip(),
            id_artista=body["id_artista"],
            videoId=body.get("videoId"),
            url=body.get("url"),
        )

from dataclasses import asdict, dataclass


@dataclass
class ArtistaRegistradoResponse:
    """Esquema ArtistaRegistradoResponse (respuesta 201 de POST /artistas)."""

    mensaje: str
    id_artista: int

    def to_dict(self):
        return asdict(self)

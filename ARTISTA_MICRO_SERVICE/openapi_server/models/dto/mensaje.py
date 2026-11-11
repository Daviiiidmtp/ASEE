from dataclasses import asdict, dataclass


@dataclass
class Mensaje:
    """Esquema Mensaje (respuestas que solo llevan un texto)."""

    mensaje: str

    def to_dict(self):
        return asdict(self)

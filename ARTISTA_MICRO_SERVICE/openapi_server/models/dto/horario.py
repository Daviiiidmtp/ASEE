from dataclasses import asdict, dataclass


@dataclass
class Horario:
    """Esquema Horario (respuesta)."""

    id_horario: int
    id_festival: int
    id_espacio: str
    id_artista: int
    stage: str
    hora: str

    def to_dict(self):
        return asdict(self)

from dataclasses import dataclass


@dataclass
class HorarioRequest:
    """Esquema HorarioRequest (cuerpo de POST y PUT /horarios)."""

    id_festival: int
    id_espacio: int
    id_artista: int
    stage: str
    hora: str

    @classmethod
    def from_dict(cls, body):
        return cls(
            id_festival=body["id_festival"],
            id_espacio=body["id_espacio"],
            id_artista=body["id_artista"],
            stage=body["stage"].strip(),
            hora=body["hora"].strip(),
        )

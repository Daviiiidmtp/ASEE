from pydantic import BaseModel

class SlotDTO(BaseModel):
    id: int | None = None
    festival_id: str
    artista_id: int
    escenario: str
    horario: str
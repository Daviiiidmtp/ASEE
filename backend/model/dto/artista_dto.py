from pydantic import BaseModel

class ArtistaDTO(BaseModel):
    id: int | None = None
    nombre: str
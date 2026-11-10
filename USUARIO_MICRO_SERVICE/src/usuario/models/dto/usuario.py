from typing import Literal, Optional

from pydantic import BaseModel, EmailStr, Field, StrictStr


class Usuario(BaseModel):
    """DTO `Usuario` (components/schemas/Usuario)."""

    id: StrictStr = Field(description="Identificador único del usuario.", examples=["1"])
    nombre: StrictStr
    apellidos: StrictStr
    email: EmailStr
    telefono: Optional[StrictStr] = None
    direccion: Optional[StrictStr] = None
    rol: Literal["cliente", "proveedor", "admin"]

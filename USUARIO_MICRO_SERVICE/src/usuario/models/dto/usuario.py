from typing import Literal, Optional

from pydantic import BaseModel, EmailStr, StrictStr


class Usuario(BaseModel):
    """DTO `Usuario` (components/schemas/Usuario)."""

    id: StrictStr
    nombre: StrictStr
    apellidos: StrictStr
    email: EmailStr
    telefono: Optional[StrictStr] = None
    direccion: Optional[StrictStr] = None
    rol: Literal["cliente", "proveedor", "admin"]

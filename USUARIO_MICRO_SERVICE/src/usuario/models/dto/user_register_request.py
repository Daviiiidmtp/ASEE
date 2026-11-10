from typing import Literal, Optional

from pydantic import BaseModel, StrictStr


class UserRegisterRequest(BaseModel):
    """DTO `UserRegisterRequest` (components/schemas/UserRegisterRequest)."""

    nombre: Optional[StrictStr] = None
    apellidos: Optional[StrictStr] = None
    email: Optional[StrictStr] = None
    rol: Optional[Literal["cliente", "proveedor", "admin"]] = None

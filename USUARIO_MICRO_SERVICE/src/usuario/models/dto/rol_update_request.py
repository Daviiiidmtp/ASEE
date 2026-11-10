from typing import Literal

from pydantic import BaseModel


class RolUpdateRequest(BaseModel):
    """DTO `RolUpdateRequest` (components/schemas/RolUpdateRequest)."""

    rol: Literal["cliente", "proveedor", "admin"]

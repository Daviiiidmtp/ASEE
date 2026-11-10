from typing import Optional, Union

from pydantic import BaseModel, StrictFloat, StrictInt, StrictStr


class ProveedorResumeResponse(BaseModel):
    """DTO `ProveedorResumeResponse` (components/schemas/ProveedorResumeResponse)."""

    id: Optional[StrictStr] = None
    nombre: Optional[StrictStr] = None
    email: Optional[StrictStr] = None
    espacio: Optional[StrictStr] = None
    alquileres_activos: Optional[Union[StrictInt, StrictFloat]] = None
    estado: Optional[StrictStr] = None

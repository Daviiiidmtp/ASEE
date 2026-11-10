from typing import Optional

from pydantic import StrictStr

from usuario.models.dto.usuario import Usuario


class Proveedor(Usuario):
    """DTO `Proveedor` (components/schemas/Proveedor): allOf Usuario + datos del servicio."""

    tipo_servicio: Optional[StrictStr] = None
    descripcion_servicio: Optional[StrictStr] = None

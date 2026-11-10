"""Cuerpos de las respuestas."""

from typing import Optional, Union

from pydantic import BaseModel, StrictFloat, StrictInt, StrictStr

from usuario.models.schemas.usuario import Usuario


class MensajeResponse(BaseModel):
    mensaje: Optional[StrictStr] = None


class MensajeUsuarioResponse(BaseModel):
    mensaje: Optional[StrictStr] = None
    usuario: Optional[Usuario] = None


class ProveedorResumeResponse(BaseModel):
    id: Optional[StrictStr] = None
    nombre: Optional[StrictStr] = None
    email: Optional[StrictStr] = None
    espacio: Optional[StrictStr] = None
    alquileres_activos: Optional[Union[StrictInt, StrictFloat]] = None
    estado: Optional[StrictStr] = None

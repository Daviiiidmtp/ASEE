"""Cuerpos de las peticiones."""

from typing import Optional

from pydantic import BaseModel, ConfigDict, StrictStr

from usuario.models.schemas.usuario import Rol


class UserRegisterRequest(BaseModel):
    """Datos del registro. Todos opcionales: el email real se toma del token."""

    nombre: Optional[StrictStr] = None
    apellidos: Optional[StrictStr] = None
    email: Optional[StrictStr] = None
    rol: Optional[Rol] = None


class RolUpdateRequest(BaseModel):
    rol: Rol


class PerfilUpdateRequest(BaseModel):
    """Datos del perfil a actualizar.

    Se acepta cualquier combinación de campos; el servicio completa los que falten
    con los del usuario y valida el resultado contra el modelo de su rol
    (Cliente, Proveedor o Admin).
    """

    model_config = ConfigDict(extra="allow")

    id: Optional[StrictStr] = None
    nombre: Optional[StrictStr] = None
    apellidos: Optional[StrictStr] = None
    email: Optional[StrictStr] = None
    telefono: Optional[StrictStr] = None
    direccion: Optional[StrictStr] = None
    rol: Optional[StrictStr] = None
    tipo_servicio: Optional[StrictStr] = None
    descripcion_servicio: Optional[StrictStr] = None

"""Modelos de usuario definidos en la especificación (Usuario, Cliente, Admin, Proveedor)."""

from typing import Literal, Optional, Union

from pydantic import BaseModel, Field, StrictStr

Rol = Literal["cliente", "proveedor", "admin"]


class Usuario(BaseModel):
    id: StrictStr = Field(description="Identificador único del usuario.", examples=["1"])
    nombre: StrictStr
    apellidos: StrictStr
    email: StrictStr
    telefono: Optional[StrictStr] = None
    direccion: Optional[StrictStr] = None
    rol: Rol


class Cliente(Usuario):
    pass


class Admin(Usuario):
    pass


class Proveedor(Usuario):
    tipo_servicio: Optional[StrictStr] = None
    descripcion_servicio: Optional[StrictStr] = None


Perfil = Union[Proveedor, Cliente, Admin]

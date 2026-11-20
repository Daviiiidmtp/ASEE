from enum import Enum
from typing import Optional

from pydantic import BaseModel, ConfigDict, EmailStr, Field, field_validator


class Rol(str, Enum):
    cliente = "cliente"
    proveedor = "proveedor"
    admin = "admin"


class EstadoConsulta(str, Enum):
    pendiente = "pendiente"
    en_proceso = "en_proceso"
    resuelta = "resuelta"
    cerrada = "cerrada"


class CategoriaContacto(str, Enum):
    general = "general"
    tecnico = "tecnico"
    pago = "pago"
    evento = "evento"
    soporte_operativo = "soporte_operativo"
    otros = "otros"


class Usuarios(BaseModel):
    model_config = ConfigDict(extra="ignore")

    id: str
    nombre: str
    apellidos: str
    email: EmailStr
    telefono: Optional[str] = None
    direccion: Optional[str] = None
    rol: Rol


class Estadisticas(BaseModel):
    metrica: str
    evento_correspondiente: str
    volumen_de_visitas: int = Field(ge=0)
    volumen_de_ventas_e_ingresos: int = Field(ge=0)


class EstadisticasFestival(BaseModel):
    numero_de_festivales: int = Field(ge=0)
    numero_de_artistas: int = Field(ge=0)
    numero_de_asistentes: int = Field(ge=0)
    numero_de_escenarios: int = Field(ge=0)


class EstadisticasAdministrativas(BaseModel):
    volumen_de_visitas: int = Field(ge=0)
    volumen_de_ventas_e_ingresos: int = Field(ge=0)
    proveedores_activos: int = Field(ge=0)
    eventos_registrados: int = Field(ge=0)


class EstadisticasVentasPorEvento(BaseModel):
    id_festival: int = Field(ge=1)
    evento_correspondiente: str
    volumen_de_visitas: int = Field(ge=0)
    volumen_de_ventas_e_ingresos: int = Field(ge=0)


class Soporte(BaseModel):
    id_consulta: int = Field(ge=1)
    usuario: Usuarios
    estado_consulta: EstadoConsulta
    mensaje: str
    categoria_contacto: CategoriaContacto


class SoporteRequest(BaseModel):
    """La consulta se asocia al usuario del token y siempre se crea pendiente."""
    mensaje: str = Field(min_length=1)
    categoria_contacto: CategoriaContacto

    @field_validator("mensaje")
    @classmethod
    def mensaje_con_texto(cls, valor):
        if not valor.strip():
            raise ValueError("no puede estar vacío ni tener solo espacios")
        return valor


class EstadoConsultaRequest(BaseModel):
    estado_consulta: EstadoConsulta


class Mensaje(BaseModel):
    mensaje: str

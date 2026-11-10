"""DTO de la API: uno por cada esquema de components/schemas de USUARIO_MICROSERVICE.yaml."""

from usuario.models.dto.proveedor import Proveedor
from usuario.models.dto.proveedor_resume_response import ProveedorResumeResponse
from usuario.models.dto.rol_update_request import RolUpdateRequest
from usuario.models.dto.user_register_request import UserRegisterRequest
from usuario.models.dto.usuario import Usuario

TODOS = [Usuario, UserRegisterRequest, ProveedorResumeResponse, RolUpdateRequest, Proveedor]

__all__ = [
    "Proveedor", "ProveedorResumeResponse",
    "RolUpdateRequest", "UserRegisterRequest", "Usuario", "TODOS",
]

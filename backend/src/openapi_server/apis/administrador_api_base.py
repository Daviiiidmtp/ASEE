# coding: utf-8

from typing import ClassVar, Dict, List, Tuple  # noqa: F401

from pydantic import Field, StrictStr
from typing import Any, List
from typing_extensions import Annotated
from openapi_server.models.actualizar_rol_usuario200_response import ActualizarRolUsuario200Response
from openapi_server.models.obtener_perfil200_response import ObtenerPerfil200Response
from openapi_server.models.proveedor_resume_response import ProveedorResumeResponse
from openapi_server.models.rol_update_request import RolUpdateRequest
from openapi_server.security_api import get_token_HTTPBearer

class BaseAdministradorApi:
    subclasses: ClassVar[Tuple] = ()

    def __init_subclass__(cls, **kwargs):
        super().__init_subclass__(**kwargs)
        BaseAdministradorApi.subclasses = BaseAdministradorApi.subclasses + (cls,)
    async def actualizar_rol_usuario(
        self,
        email: Annotated[StrictStr, Field(description="Email del usuario a actualizar")],
        rol_update_request: Annotated[RolUpdateRequest, Field(description="Objeto que contiene el nuevo rol a asignar.")],
    ) -> ActualizarRolUsuario200Response:
        """Cambia el rol asociado al usuario identificado por su correo. Solo un administrador puede realizar esta operación."""
        ...


    async def obtener_proveedores_control(
        self,
    ) -> List[ProveedorResumeResponse]:
        """Devuelve información resumida de los proveedores para tareas de control administrativo. Requiere permisos de administrador. """
        ...


    async def obtener_usuarios_todos(
        self,
    ) -> List[ObtenerPerfil200Response]:
        """Devuelve los perfiles registrados para tareas de administración. Requiere autenticación y permisos de administrador."""
        ...

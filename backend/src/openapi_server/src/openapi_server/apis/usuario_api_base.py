# coding: utf-8

from typing import ClassVar, Dict, List, Tuple  # noqa: F401

from pydantic import Field
from typing import Any
from typing_extensions import Annotated
from openapi_server.models.actualizar_perfil_request import ActualizarPerfilRequest
from openapi_server.models.desactivar_cuenta200_response import DesactivarCuenta200Response
from openapi_server.models.eliminar_cuenta200_response import EliminarCuenta200Response
from openapi_server.models.obtener_perfil200_response import ObtenerPerfil200Response
from openapi_server.models.registrar_con_token200_response import RegistrarConToken200Response
from openapi_server.models.user_register_request import UserRegisterRequest
from openapi_server.security_api import get_token_HTTPBearer

class BaseUsuarioApi:
    subclasses: ClassVar[Tuple] = ()

    def __init_subclass__(cls, **kwargs):
        super().__init_subclass__(**kwargs)
        BaseUsuarioApi.subclasses = BaseUsuarioApi.subclasses + (cls,)
    async def actualizar_perfil(
        self,
        actualizar_perfil_request: Annotated[ActualizarPerfilRequest, Field(description="Objeto completo con los datos actualizados del perfil.")],
    ) -> ActualizarPerfilRequest:
        """Actualiza los datos del perfil autenticado. El tipo de perfil enviado debe corresponder al rol del usuario."""
        ...


    async def desactivar_cuenta(
        self,
    ) -> DesactivarCuenta200Response:
        """Desactiva la cuenta asociada al token actual e impide que vuelva a iniciar sesión. Requiere autenticación."""
        ...


    async def eliminar_cuenta(
        self,
    ) -> EliminarCuenta200Response:
        """Elimina la cuenta asociada a la sesión actual y sus datos de usuario. Requiere un token válido."""
        ...


    async def obtener_perfil(
        self,
    ) -> ObtenerPerfil200Response:
        """Valida el token de acceso y devuelve el perfil asociado a la sesión autenticada, incluyendo los datos propios del rol del usuario. Este endpoint también se utiliza para validar identidad y permisos desde otros microservicios. """
        ...


    async def registrar_con_token(
        self,
        user_register_request: Annotated[UserRegisterRequest, Field(description="Datos del usuario a registrar.")],
    ) -> RegistrarConToken200Response:
        """Valida el token y crea o completa el perfil local con los datos proporcionados durante el registro."""
        ...

# coding: utf-8

from typing import Dict, List  # noqa: F401
import importlib
import pkgutil

from openapi_server.apis.usuario_api_base import BaseUsuarioApi
import openapi_server.impl

from fastapi import (  # noqa: F401
    APIRouter,
    Body,
    Cookie,
    Depends,
    Form,
    Header,
    HTTPException,
    Path,
    Query,
    Response,
    Security,
    status,
)

from openapi_server.models.extra_models import TokenModel  # noqa: F401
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

router = APIRouter()

ns_pkg = openapi_server.impl
for _, name, _ in pkgutil.iter_modules(ns_pkg.__path__, ns_pkg.__name__ + "."):
    importlib.import_module(name)


@router.put(
    "/users",
    responses={
        200: {"model": ActualizarPerfilRequest, "description": "Perfil actualizado correctamente"},
    },
    tags=["Usuario"],
    summary="Actualización de los datos del perfil del usuario correspondiente al token actual.",
    response_model_by_alias=True,
)
async def actualizar_perfil(
    actualizar_perfil_request: Annotated[ActualizarPerfilRequest, Field(description="Objeto completo con los datos actualizados del perfil.")] = Body(None, description="Objeto completo con los datos actualizados del perfil."),
    token_HTTPBearer: TokenModel = Security(
        get_token_HTTPBearer
    ),
) -> ActualizarPerfilRequest:
    """Actualiza los datos del perfil autenticado. El tipo de perfil enviado debe corresponder al rol del usuario."""
    if not BaseUsuarioApi.subclasses:
        raise HTTPException(status_code=500, detail="Not implemented")
    return await BaseUsuarioApi.subclasses[0]().actualizar_perfil(actualizar_perfil_request)


@router.post(
    "/users/disable",
    responses={
        200: {"model": DesactivarCuenta200Response, "description": "Cuenta desactivada correctamente"},
        404: {"description": "Usuario no encontrado"},
        500: {"description": "Error interno del servidor"},
    },
    tags=["Usuario"],
    summary="Desactivar la cuenta del usuario con el token actual.",
    response_model_by_alias=True,
)
async def desactivar_cuenta(
    token_HTTPBearer: TokenModel = Security(
        get_token_HTTPBearer
    ),
) -> DesactivarCuenta200Response:
    """Desactiva la cuenta asociada al token actual e impide que vuelva a iniciar sesión. Requiere autenticación."""
    if not BaseUsuarioApi.subclasses:
        raise HTTPException(status_code=500, detail="Not implemented")
    return await BaseUsuarioApi.subclasses[0]().desactivar_cuenta()


@router.delete(
    "/users",
    responses={
        200: {"model": EliminarCuenta200Response, "description": "Cuenta eliminada correctamente"},
        404: {"description": "Usuario no encontrado"},
        500: {"description": "Error interno del servidor"},
    },
    tags=["Usuario"],
    summary="Eliminar la cuenta del usuario con el token actual.",
    response_model_by_alias=True,
)
async def eliminar_cuenta(
    token_HTTPBearer: TokenModel = Security(
        get_token_HTTPBearer
    ),
) -> EliminarCuenta200Response:
    """Elimina la cuenta asociada a la sesión actual y sus datos de usuario. Requiere un token válido."""
    if not BaseUsuarioApi.subclasses:
        raise HTTPException(status_code=500, detail="Not implemented")
    return await BaseUsuarioApi.subclasses[0]().eliminar_cuenta()


@router.get(
    "/users",
    responses={
        200: {"model": ObtenerPerfil200Response, "description": "Perfil obtenido con éxito"},
        404: {"description": "Usuario no encontrado"},
    },
    tags=["Usuario"],
    summary="Obtener el perfil y datos del usuario con el token actual.",
    response_model_by_alias=True,
)
async def obtener_perfil(
    token_HTTPBearer: TokenModel = Security(
        get_token_HTTPBearer
    ),
) -> ObtenerPerfil200Response:
    """Valida el token de acceso y devuelve el perfil asociado a la sesión autenticada, incluyendo los datos propios del rol del usuario. Este endpoint también se utiliza para validar identidad y permisos desde otros microservicios. """
    if not BaseUsuarioApi.subclasses:
        raise HTTPException(status_code=500, detail="Not implemented")
    return await BaseUsuarioApi.subclasses[0]().obtener_perfil()


@router.post(
    "/users",
    responses={
        200: {"model": RegistrarConToken200Response, "description": "Registro correcto"},
        401: {"description": "No Autorizado"},
    },
    tags=["Usuario"],
    summary="Registro de usuario a partir de un token e información del usuario.",
    response_model_by_alias=True,
)
async def registrar_con_token(
    user_register_request: Annotated[UserRegisterRequest, Field(description="Datos del usuario a registrar.")] = Body(None, description="Datos del usuario a registrar."),
    token_HTTPBearer: TokenModel = Security(
        get_token_HTTPBearer
    ),
) -> RegistrarConToken200Response:
    """Valida el token y crea o completa el perfil local con los datos proporcionados durante el registro."""
    if not BaseUsuarioApi.subclasses:
        raise HTTPException(status_code=500, detail="Not implemented")
    return await BaseUsuarioApi.subclasses[0]().registrar_con_token(user_register_request)

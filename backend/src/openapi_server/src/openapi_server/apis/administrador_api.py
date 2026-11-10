# coding: utf-8

from typing import Dict, List  # noqa: F401
import importlib
import pkgutil

from openapi_server.apis.administrador_api_base import BaseAdministradorApi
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
from pydantic import Field, StrictStr
from typing import Any, List
from typing_extensions import Annotated
from openapi_server.models.actualizar_rol_usuario200_response import ActualizarRolUsuario200Response
from openapi_server.models.obtener_perfil200_response import ObtenerPerfil200Response
from openapi_server.models.proveedor_resume_response import ProveedorResumeResponse
from openapi_server.models.rol_update_request import RolUpdateRequest
from openapi_server.security_api import get_token_HTTPBearer

router = APIRouter()

ns_pkg = openapi_server.impl
for _, name, _ in pkgutil.iter_modules(ns_pkg.__path__, ns_pkg.__name__ + "."):
    importlib.import_module(name)


@router.put(
    "/users/{email}/rol",
    responses={
        200: {"model": ActualizarRolUsuario200Response, "description": "Rol actualizado correctamente"},
        403: {"description": "Acceso denegado"},
        404: {"description": "Usuario no encontrado"},
    },
    tags=["Administrador"],
    summary="Actualizar el rol de un usuario",
    response_model_by_alias=True,
)
async def actualizar_rol_usuario(
    email: Annotated[StrictStr, Field(description="Email del usuario a actualizar")] = Path(..., description="Email del usuario a actualizar"),
    rol_update_request: Annotated[RolUpdateRequest, Field(description="Objeto que contiene el nuevo rol a asignar.")] = Body(None, description="Objeto que contiene el nuevo rol a asignar."),
    token_HTTPBearer: TokenModel = Security(
        get_token_HTTPBearer
    ),
) -> ActualizarRolUsuario200Response:
    """Cambia el rol asociado al usuario identificado por su correo. Solo un administrador puede realizar esta operación."""
    if not BaseAdministradorApi.subclasses:
        raise HTTPException(status_code=500, detail="Not implemented")
    return await BaseAdministradorApi.subclasses[0]().actualizar_rol_usuario(email, rol_update_request)


@router.get(
    "/users/proveedores",
    responses={
        200: {"model": List[ProveedorResumeResponse], "description": "Datos de control de proveedores obtenidos"},
        403: {"description": "Acceso denegado"},
    },
    tags=["Administrador"],
    summary="Obtener un resumen de todos los proveedores. Solo para Administradores.",
    response_model_by_alias=True,
)
async def obtener_proveedores_control(
    token_HTTPBearer: TokenModel = Security(
        get_token_HTTPBearer
    ),
) -> List[ProveedorResumeResponse]:
    """Devuelve información resumida de los proveedores para tareas de control administrativo. Requiere permisos de administrador. """
    if not BaseAdministradorApi.subclasses:
        raise HTTPException(status_code=500, detail="Not implemented")
    return await BaseAdministradorApi.subclasses[0]().obtener_proveedores_control()


@router.get(
    "/users/all",
    responses={
        200: {"model": List[ObtenerPerfil200Response], "description": "Lista de usuarios obtenida exitosamente"},
        403: {"description": "Acceso denegado, requiere permisos de Administrador"},
    },
    tags=["Administrador"],
    summary="Listado de todos los usuarios. Importante, es solo para el rol admin.",
    response_model_by_alias=True,
)
async def obtener_usuarios_todos(
    token_HTTPBearer: TokenModel = Security(
        get_token_HTTPBearer
    ),
) -> List[ObtenerPerfil200Response]:
    """Devuelve los perfiles registrados para tareas de administración. Requiere autenticación y permisos de administrador."""
    if not BaseAdministradorApi.subclasses:
        raise HTTPException(status_code=500, detail="Not implemented")
    return await BaseAdministradorApi.subclasses[0]().obtener_usuarios_todos()

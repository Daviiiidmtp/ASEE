from fastapi import APIRouter, Body, Depends, Path, Security
from fastapi.responses import JSONResponse
from pydantic import EmailStr

from usuario.controllers import documentacion as doc
from usuario.controllers.dependencias import get_administrador_service
from usuario.models.dto import RolUpdateRequest
from usuario.security.firebase_auth import Sesion, get_sesion
from usuario.services.administrador_service import AdministradorService

router = APIRouter(tags=["Administrador"])


@router.get(
    "/users/all",
    operation_id="obtener_usuarios_todos",
    summary="Listado de todos los usuarios. Importante, es solo para el rol admin.",
    description="Devuelve los perfiles registrados para tareas de administración. Requiere autenticación y permisos de administrador.",
    responses=doc.OBTENER_USUARIOS_TODOS,
)
async def obtener_usuarios_todos(
    sesion: Sesion = Security(get_sesion),
    servicio: AdministradorService = Depends(get_administrador_service),
):
    return JSONResponse(servicio.listar_usuarios(sesion))


@router.put(
    "/users/{email}/rol",
    operation_id="actualizar_rol_usuario",
    summary="Actualizar el rol de un usuario",
    description="Cambia el rol asociado al usuario identificado por su correo. Solo un administrador puede realizar esta operación.",
    responses=doc.ACTUALIZAR_ROL_USUARIO,
)
async def actualizar_rol_usuario(
    email: EmailStr = Path(..., description="Email del usuario a actualizar"),
    rol_update_request: RolUpdateRequest = Body(..., description="Objeto que contiene el nuevo rol a asignar."),
    sesion: Sesion = Security(get_sesion),
    servicio: AdministradorService = Depends(get_administrador_service),
):
    return JSONResponse(servicio.cambiar_rol(sesion, email, rol_update_request.rol))


@router.get(
    "/users/proveedores",
    operation_id="obtener_proveedores_control",
    summary="Obtener un resumen de todos los proveedores. Solo para Administradores.",
    description=(
        'Devuelve información resumida de los proveedores para tareas de\n'
        'control administrativo. Requiere permisos de administrador.\n'
    ),
    responses=doc.OBTENER_PROVEEDORES_CONTROL,
)
async def obtener_proveedores_control(
    sesion: Sesion = Security(get_sesion),
    servicio: AdministradorService = Depends(get_administrador_service),
):
    return JSONResponse(await servicio.resumen_proveedores(sesion))

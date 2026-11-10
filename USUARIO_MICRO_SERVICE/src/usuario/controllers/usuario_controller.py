from typing import Union

from fastapi import APIRouter, Body, Depends, Security
from fastapi.responses import JSONResponse

from usuario.controllers import documentacion as doc
from usuario.controllers.dependencias import get_usuario_service
from usuario.models.dto import Proveedor, UserRegisterRequest, Usuario
from usuario.security.firebase_auth import Sesion, get_sesion
from usuario.services.usuario_service import UsuarioService

router = APIRouter(tags=["Usuario"])


@router.get(
    "/users",
    operation_id="obtener_perfil",
    summary="Obtener el perfil y datos del usuario con el token actual.",
    description=(
        'Valida el token de acceso y devuelve el perfil asociado a la sesión\n'
        'autenticada, incluyendo los datos propios del rol del usuario. Este\n'
        'endpoint también se utiliza para validar identidad y permisos desde\n'
        'otros microservicios.\n'
    ),
    responses=doc.OBTENER_PERFIL,
)
async def obtener_perfil(
    sesion: Sesion = Security(get_sesion),
    servicio: UsuarioService = Depends(get_usuario_service),
):
    return JSONResponse(servicio.obtener_perfil(sesion))


@router.post(
    "/users",
    operation_id="registrar_con_token",
    summary="Registro de usuario a partir de un token e información del usuario.",
    description="Valida el token y crea o completa el perfil local con los datos proporcionados durante el registro.",
    responses=doc.REGISTRAR_CON_TOKEN,
)
async def registrar_con_token(
    user_register_request: UserRegisterRequest = Body(..., description="Datos del usuario a registrar."),
    sesion: Sesion = Security(get_sesion),
    servicio: UsuarioService = Depends(get_usuario_service),
):
    return JSONResponse(servicio.registrar(sesion, user_register_request))


@router.put(
    "/users",
    operation_id="actualizar_perfil",
    summary="Actualización de los datos del perfil del usuario correspondiente al token actual.",
    description="Actualiza los datos del perfil autenticado. El tipo de perfil enviado debe corresponder al rol del usuario.",
    responses=doc.ACTUALIZAR_PERFIL,
)
async def actualizar_perfil(
    perfil: Union[Proveedor, Usuario] = Body(
        ..., description="Objeto completo con los datos actualizados del perfil."
    ),
    sesion: Sesion = Security(get_sesion),
    servicio: UsuarioService = Depends(get_usuario_service),
):
    # El servicio comprueba que el perfil corresponde al rol del usuario y lo valida con su DTO.
    return JSONResponse(servicio.actualizar_perfil(sesion, perfil.model_dump(exclude_unset=True)))


@router.delete(
    "/users",
    operation_id="eliminar_cuenta",
    summary="Eliminar la cuenta del usuario con el token actual.",
    description="Elimina la cuenta asociada a la sesión actual y sus datos de usuario. Requiere un token válido.",
    responses=doc.ELIMINAR_CUENTA,
)
async def eliminar_cuenta(
    sesion: Sesion = Security(get_sesion),
    servicio: UsuarioService = Depends(get_usuario_service),
):
    return JSONResponse(servicio.eliminar(sesion))


@router.post(
    "/users/disable",
    operation_id="desactivar_cuenta",
    summary="Desactivar la cuenta del usuario con el token actual.",
    description="Desactiva la cuenta asociada al token actual e impide que vuelva a iniciar sesión. Requiere autenticación.",
    responses=doc.DESACTIVAR_CUENTA,
)
async def desactivar_cuenta(
    sesion: Sesion = Security(get_sesion),
    servicio: UsuarioService = Depends(get_usuario_service),
):
    return JSONResponse(servicio.desactivar(sesion))

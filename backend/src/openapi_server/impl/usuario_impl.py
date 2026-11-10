from fastapi import HTTPException
from fastapi.responses import JSONResponse
from firebase_admin import auth
from pydantic import ValidationError

from openapi_server import config
from openapi_server.apis.usuario_api_base import BaseUsuarioApi
from openapi_server.database import SessionLocal
from openapi_server.models.admin import Admin
from openapi_server.models.cliente import Cliente
from openapi_server.models.proveedor import Proveedor
from openapi_server.entities import UsuarioDB
from openapi_server.repositorio import a_dict, buscar_por_email
from openapi_server.security_api import sesion

MODELOS = {"cliente": Cliente, "proveedor": Proveedor, "admin": Admin}


def _usuario_activo(db):
    usuario = buscar_por_email(db, sesion()["email"])
    if not usuario:
        raise HTTPException(status_code=404, detail="Usuario no encontrado")
    if not usuario.activo:
        raise HTTPException(status_code=403, detail="La cuenta está desactivada")
    return usuario


class UsuarioImpl(BaseUsuarioApi):

    async def obtener_perfil(self):
        with SessionLocal() as db:
            return JSONResponse(a_dict(_usuario_activo(db)))

    async def registrar_con_token(self, user_register_request):
        datos = sesion()
        email = datos["email"]
        if email in config.ADMIN_EMAILS:
            rol = "admin"
        else:
            rol = user_register_request.rol or "cliente"
            if rol == "admin":
                raise HTTPException(status_code=403, detail="No se puede registrar como administrador")

        with SessionLocal() as db:
            usuario = buscar_por_email(db, email)
            if usuario is None:
                usuario = UsuarioDB(
                    uid=datos["uid"],
                    nombre=user_register_request.nombre.strip() or datos["nombre"],
                    apellidos=user_register_request.apellidos.strip(),
                    email=email,
                    rol=rol,
                    activo=True,
                )
                db.add(usuario)
                mensaje = "Registro correcto"
            else:
                if not usuario.activo:
                    raise HTTPException(status_code=403, detail="La cuenta está desactivada")
                usuario.nombre = user_register_request.nombre.strip() or usuario.nombre
                usuario.apellidos = user_register_request.apellidos.strip() or usuario.apellidos
                usuario.uid = usuario.uid or datos["uid"]
                mensaje = "El usuario ya estaba registrado"
            db.commit()
            db.refresh(usuario)
            return JSONResponse({"mensaje": mensaje, "usuario": a_dict(usuario)})

    async def actualizar_perfil(self, actualizar_perfil_request):
        try:
            cuerpo = await sesion()["request"].json()
        except ValueError:
            raise HTTPException(status_code=400, detail="El cuerpo no es un JSON válido")
        if not isinstance(cuerpo, dict):
            raise HTTPException(status_code=400, detail="El cuerpo debe ser un objeto")

        with SessionLocal() as db:
            usuario = _usuario_activo(db)
            completo = {"id": str(usuario.id), "email": usuario.email, "rol": usuario.rol, **cuerpo}
            if completo["rol"] != usuario.rol:
                raise HTTPException(status_code=400, detail="El tipo de perfil no corresponde al rol del usuario")
            if str(completo["email"]).lower() != usuario.email:
                raise HTTPException(status_code=400, detail="No se puede cambiar el email")
            try:
                perfil = MODELOS[usuario.rol].model_validate(completo)
            except ValidationError as error:
                raise HTTPException(status_code=422, detail=error.errors(include_url=False, include_context=False))

            usuario.nombre = perfil.nombre
            usuario.apellidos = perfil.apellidos
            usuario.telefono = perfil.telefono
            usuario.direccion = perfil.direccion
            if usuario.rol == "proveedor":
                usuario.tipo_servicio = perfil.tipo_servicio
                usuario.descripcion_servicio = perfil.descripcion_servicio
            db.commit()
            db.refresh(usuario)
            return JSONResponse(a_dict(usuario))

    async def desactivar_cuenta(self):
        with SessionLocal() as db:
            usuario = _usuario_activo(db)
            usuario.activo = False
            db.commit()
            db.refresh(usuario)
            return JSONResponse({"mensaje": "Cuenta desactivada correctamente", "usuario": a_dict(usuario)})

    async def eliminar_cuenta(self):
        with SessionLocal() as db:
            usuario = buscar_por_email(db, sesion()["email"])
            if not usuario:
                raise HTTPException(status_code=404, detail="Usuario no encontrado")
            uid = usuario.uid
            db.delete(usuario)
            db.commit()
        if uid and not config.AUTH_DEV:
            try:
                auth.delete_user(uid)
            except Exception:
                pass
        return JSONResponse({"mensaje": "Cuenta eliminada correctamente"})

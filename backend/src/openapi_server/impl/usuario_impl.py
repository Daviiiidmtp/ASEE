from fastapi import HTTPException
from fastapi.responses import JSONResponse

from openapi_server import config
from openapi_server.apis.usuario_api_base import BaseUsuarioApi
from openapi_server.database import SessionLocal
from openapi_server.entities import UsuarioDB
from openapi_server.repositorio import a_dict, buscar_por_email
from openapi_server.security_api import sesion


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
        raise HTTPException(status_code=501, detail="Pendiente de implementar")

    async def desactivar_cuenta(self):
        raise HTTPException(status_code=501, detail="Pendiente de implementar")

    async def eliminar_cuenta(self):
        raise HTTPException(status_code=501, detail="Pendiente de implementar")

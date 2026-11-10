from fastapi import HTTPException
from fastapi.responses import JSONResponse
from sqlalchemy import select

from openapi_server import clientes
from openapi_server.apis.administrador_api_base import BaseAdministradorApi
from openapi_server.database import SessionLocal
from openapi_server.entities import UsuarioDB
from openapi_server.repositorio import a_dict, buscar_por_email
from openapi_server.security_api import sesion

ESTADOS_CERRADOS = ("cancelado", "finalizado")


def _exigir_admin(db):
    usuario = buscar_por_email(db, sesion()["email"])
    if not usuario or not usuario.activo or usuario.rol != "admin":
        raise HTTPException(status_code=403, detail="Acceso denegado, requiere permisos de Administrador")
    return usuario


class AdministradorImpl(BaseAdministradorApi):

    async def obtener_usuarios_todos(self):
        with SessionLocal() as db:
            _exigir_admin(db)
            usuarios = db.scalars(select(UsuarioDB).order_by(UsuarioDB.id)).all()
            return JSONResponse([a_dict(u) for u in usuarios])

    async def actualizar_rol_usuario(self, email, rol_update_request):
        if rol_update_request is None:
            raise HTTPException(status_code=422, detail="Falta el nuevo rol")
        with SessionLocal() as db:
            _exigir_admin(db)
            usuario = buscar_por_email(db, email)
            if not usuario:
                raise HTTPException(status_code=404, detail="Usuario no encontrado")
            usuario.rol = rol_update_request.rol
            db.commit()
            db.refresh(usuario)
            return JSONResponse({"mensaje": "Rol actualizado correctamente", "usuario": a_dict(usuario)})

    async def obtener_proveedores_control(self):
        with SessionLocal() as db:
            _exigir_admin(db)
            proveedores = db.scalars(
                select(UsuarioDB).where(UsuarioDB.rol == "proveedor").order_by(UsuarioDB.id)
            ).all()

        resultado = []
        for proveedor in proveedores:
            alquileres = await clientes.alquileres_de_proveedor(proveedor.email, sesion()["token"])
            activos = [a for a in alquileres if a.get("estado") not in ESTADOS_CERRADOS]
            espacio = activos[0].get("negocio") if activos else None
            resultado.append({
                "id": str(proveedor.id),
                "nombre": f"{proveedor.nombre} {proveedor.apellidos}".strip(),
                "email": proveedor.email,
                "espacio": espacio or "Sin espacio",
                "alquileres_activos": len(activos),
                "estado": "activo" if proveedor.activo else "inactivo",
            })
        return JSONResponse(resultado)

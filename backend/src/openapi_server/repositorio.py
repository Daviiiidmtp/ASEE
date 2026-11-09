from sqlalchemy import select

from openapi_server.entities import UsuarioDB


def a_dict(usuario):
    datos = {
        "id": str(usuario.id),
        "nombre": usuario.nombre,
        "apellidos": usuario.apellidos,
        "email": usuario.email,
        "telefono": usuario.telefono,
        "direccion": usuario.direccion,
        "rol": usuario.rol,
    }
    if usuario.rol == "proveedor":
        datos["tipo_servicio"] = usuario.tipo_servicio
        datos["descripcion_servicio"] = usuario.descripcion_servicio
    return datos


def buscar_por_email(db, email):
    return db.scalar(select(UsuarioDB).where(UsuarioDB.email == email.lower()))

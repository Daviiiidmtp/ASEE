"""Respuestas tal como aparecen en USUARIO_MICROSERVICE.yaml.

La especificación define algunas respuestas en línea (sin nombre en components/schemas),
así que se documentan aquí con el mismo esquema en lugar de crear DTO que no existen en ella.
"""


def _ref(nombre):
    return {"$ref": f"#/components/schemas/{nombre}"}


def _json(descripcion, esquema):
    return {"description": descripcion, "content": {"application/json": {"schema": esquema}}}


def _mensaje(ejemplo, con_usuario=False):
    propiedades = {"mensaje": {"type": "string", "example": ejemplo}}
    if con_usuario:
        propiedades["usuario"] = _ref("Usuario")
    return {"type": "object", "properties": propiedades}


# Perfil según el rol: Proveedor para `proveedor`, Usuario para `cliente` y `admin`.
PERFIL = {
    "oneOf": [_ref("Proveedor"), _ref("Usuario")],
    "discriminator": {
        "propertyName": "rol",
        "mapping": {
            "proveedor": "#/components/schemas/Proveedor",
            "cliente": "#/components/schemas/Usuario",
            "admin": "#/components/schemas/Usuario",
        },
    },
}

OBTENER_PERFIL = {
    200: _json("Perfil obtenido con éxito", PERFIL),
    404: {"description": "Usuario no encontrado"},
}
REGISTRAR_CON_TOKEN = {
    200: _json("Registro correcto", _mensaje("Registro correcto", con_usuario=True)),
    401: {"description": "No Autorizado"},
}
ACTUALIZAR_PERFIL = {
    200: _json("Perfil actualizado correctamente", PERFIL),
}
ELIMINAR_CUENTA = {
    200: _json("Cuenta eliminada correctamente", _mensaje("Cuenta eliminada correctamente")),
    404: {"description": "Usuario no encontrado"},
    500: {"description": "Error interno del servidor"},
}
DESACTIVAR_CUENTA = {
    200: _json("Cuenta desactivada correctamente", _mensaje("Cuenta desactivada correctamente", con_usuario=True)),
    404: {"description": "Usuario no encontrado"},
    500: {"description": "Error interno del servidor"},
}
OBTENER_USUARIOS_TODOS = {
    200: _json("Lista de usuarios obtenida exitosamente", {"type": "array", "items": PERFIL}),
    403: {"description": "Acceso denegado, requiere permisos de Administrador"},
}
ACTUALIZAR_ROL_USUARIO = {
    200: _json("Rol actualizado correctamente", _mensaje("Rol actualizado correctamente", con_usuario=True)),
    403: {"description": "Acceso denegado"},
    404: {"description": "Usuario no encontrado"},
}
OBTENER_PROVEEDORES_CONTROL = {
    200: _json("Datos de control de proveedores obtenidos",
               {"type": "array", "items": _ref("ProveedorResumeResponse")}),
    403: {"description": "Acceso denegado"},
}

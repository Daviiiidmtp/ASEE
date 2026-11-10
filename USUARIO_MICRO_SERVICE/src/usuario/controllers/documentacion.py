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

NO_AUTORIZADO = {"description": "No autorizado, falta el token o no es válido"}
NO_ENCONTRADO = {"description": "Usuario no encontrado"}
ERROR_INTERNO = {"description": "Error interno del servidor"}

OBTENER_PERFIL = {
    200: _json("Perfil obtenido con éxito", PERFIL),
    401: NO_AUTORIZADO,
    403: {"description": "La cuenta está desactivada"},
    404: NO_ENCONTRADO,
}
REGISTRAR_CON_TOKEN = {
    200: _json("Registro correcto", _mensaje("Registro correcto", con_usuario=True)),
    401: NO_AUTORIZADO,
    403: {"description": "No se puede registrar como administrador o la cuenta está desactivada"},
    422: {"description": "Datos de registro no válidos (por ejemplo, un rol que no existe)"},
}
ACTUALIZAR_PERFIL = {
    200: _json("Perfil actualizado correctamente", PERFIL),
    400: {"description": "El rol, el email o el id enviados no corresponden al usuario del token"},
    401: NO_AUTORIZADO,
    403: {"description": "La cuenta está desactivada"},
    404: NO_ENCONTRADO,
    422: {"description": "Faltan campos obligatorios o tienen un formato no válido"},
}
ELIMINAR_CUENTA = {
    200: _json("Cuenta eliminada correctamente", _mensaje("Cuenta eliminada correctamente")),
    401: NO_AUTORIZADO,
    404: NO_ENCONTRADO,
    500: ERROR_INTERNO,
}
DESACTIVAR_CUENTA = {
    200: _json("Cuenta desactivada correctamente", _mensaje("Cuenta desactivada correctamente", con_usuario=True)),
    401: NO_AUTORIZADO,
    403: {"description": "La cuenta ya está desactivada"},
    404: NO_ENCONTRADO,
    500: ERROR_INTERNO,
}
OBTENER_USUARIOS_TODOS = {
    200: _json("Lista de usuarios obtenida exitosamente", {"type": "array", "items": PERFIL}),
    401: NO_AUTORIZADO,
    403: {"description": "Acceso denegado, requiere permisos de Administrador"},
}
ACTUALIZAR_ROL_USUARIO = {
    200: _json("Rol actualizado correctamente", _mensaje("Rol actualizado correctamente", con_usuario=True)),
    401: NO_AUTORIZADO,
    403: {"description": "Acceso denegado"},
    404: NO_ENCONTRADO,
    422: {"description": "El rol o el email no son válidos"},
}
OBTENER_PROVEEDORES_CONTROL = {
    200: _json("Datos de control de proveedores obtenidos",
               {"type": "array", "items": _ref("ProveedorResumeResponse")}),
    401: NO_AUTORIZADO,
    403: {"description": "Acceso denegado"},
}

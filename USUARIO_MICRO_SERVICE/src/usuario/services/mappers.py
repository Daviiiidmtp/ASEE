from usuario.models.entities import UsuarioDB


def usuario_a_dict(usuario: UsuarioDB):
    """Convierte la entidad de BD en el JSON que define la especificación (Usuario/Proveedor)."""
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

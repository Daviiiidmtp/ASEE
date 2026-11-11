from usuario.clients import espacios_client
from usuario.repositories.usuario_repository import UsuarioRepository
from usuario.security.firebase_auth import Sesion
from usuario.services.errores import AccesoDenegado, NoEncontrado
from usuario.services.mappers import usuario_a_dict

ESTADOS_CERRADOS = ("cancelado", "finalizado")


class AdministradorService:
    """Operaciones reservadas al rol admin."""

    def __init__(self, repositorio: UsuarioRepository):
        self.repositorio = repositorio

    def _exigir_admin(self, sesion: Sesion):
        usuario = self.repositorio.buscar_por_email(sesion.email)
        if not usuario or not usuario.activo or usuario.rol != "admin":
            raise AccesoDenegado("Acceso denegado, requiere permisos de Administrador")
        return usuario

    def listar_usuarios(self, sesion: Sesion):
        self._exigir_admin(sesion)
        return [usuario_a_dict(u) for u in self.repositorio.listar_todos()]

    def cambiar_rol(self, sesion: Sesion, email, rol):
        self._exigir_admin(sesion)
        usuario = self.repositorio.buscar_por_email(email)
        if not usuario:
            raise NoEncontrado()
        usuario.rol = rol
        usuario = self.repositorio.guardar(usuario)
        return {"mensaje": "Rol actualizado correctamente", "usuario": usuario_a_dict(usuario)}

    async def resumen_proveedores(self, sesion: Sesion):
        self._exigir_admin(sesion)
        resultado = []
        for proveedor in self.repositorio.listar_por_rol("proveedor"):
            # Espacios identifica al proveedor por su id de Usuario
            alquileres = await espacios_client.alquileres_de_proveedor(str(proveedor.id), sesion.token)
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
        return resultado

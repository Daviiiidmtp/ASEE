from pydantic import ValidationError

from usuario import config
from usuario.models.entities import UsuarioDB
from usuario.models.dto import Proveedor, UserRegisterRequest, Usuario
from usuario.repositories.usuario_repository import UsuarioRepository
from usuario.security.firebase_auth import Sesion, eliminar_usuario_firebase
from usuario.services.errores import (
    AccesoDenegado,
    DatosInvalidos,
    NoEncontrado,
    PeticionInvalida,
)
from usuario.services.mappers import usuario_a_dict

# El DTO de cada rol, igual que el discriminador `rol` de la especificación.
MODELOS_PERFIL = {"cliente": Usuario, "proveedor": Proveedor, "admin": Usuario}


def _texto(valor):
    return (valor or "").strip()


class UsuarioService:
    """Operaciones del usuario sobre su propia cuenta."""

    def __init__(self, repositorio: UsuarioRepository):
        self.repositorio = repositorio

    def _usuario_activo(self, email):
        usuario = self.repositorio.buscar_por_email(email)
        if not usuario:
            raise NoEncontrado()
        if not usuario.activo:
            raise AccesoDenegado("La cuenta está desactivada")
        return usuario

    def obtener_perfil(self, sesion: Sesion):
        return usuario_a_dict(self._usuario_activo(sesion.email))

    def registrar(self, sesion: Sesion, peticion: UserRegisterRequest):
        email = sesion.email
        if email in config.ADMIN_EMAILS:
            rol = "admin"
        else:
            rol = peticion.rol or "cliente"
            if rol == "admin":
                raise AccesoDenegado("No se puede registrar como administrador")

        usuario = self.repositorio.buscar_por_email(email)
        if usuario is None:
            usuario = self.repositorio.crear(UsuarioDB(
                uid=sesion.uid,
                nombre=_texto(peticion.nombre) or _texto(sesion.nombre) or email.split("@")[0],
                apellidos=_texto(peticion.apellidos),
                email=email,
                rol=rol,
                activo=True,
            ))
            mensaje = "Registro correcto"
        else:
            if not usuario.activo:
                raise AccesoDenegado("La cuenta está desactivada")
            usuario.nombre = _texto(peticion.nombre) or usuario.nombre
            usuario.apellidos = _texto(peticion.apellidos) or usuario.apellidos
            usuario.uid = usuario.uid or sesion.uid
            usuario = self.repositorio.guardar(usuario)
            mensaje = "El usuario ya estaba registrado"
        return {"mensaje": mensaje, "usuario": usuario_a_dict(usuario)}

    def actualizar_perfil(self, sesion: Sesion, cuerpo):
        if not isinstance(cuerpo, dict):
            raise PeticionInvalida("El cuerpo debe ser un objeto")

        usuario = self._usuario_activo(sesion.email)
        completo = {"id": str(usuario.id), "email": usuario.email, "rol": usuario.rol, **cuerpo}
        if completo["rol"] != usuario.rol:
            raise PeticionInvalida("El tipo de perfil no corresponde al rol del usuario")
        if str(completo["id"]) != str(usuario.id):
            raise PeticionInvalida("No se puede cambiar el id")
        if str(completo["email"]).lower() != usuario.email:
            raise PeticionInvalida("No se puede cambiar el email")
        try:
            perfil = MODELOS_PERFIL[usuario.rol].model_validate(completo)
        except ValidationError as error:
            raise DatosInvalidos(error.errors(include_url=False, include_context=False))

        usuario.nombre = perfil.nombre
        usuario.apellidos = perfil.apellidos
        usuario.telefono = perfil.telefono
        usuario.direccion = perfil.direccion
        if usuario.rol == "proveedor":
            usuario.tipo_servicio = perfil.tipo_servicio
            usuario.descripcion_servicio = perfil.descripcion_servicio
        return usuario_a_dict(self.repositorio.guardar(usuario))

    def desactivar(self, sesion: Sesion):
        usuario = self._usuario_activo(sesion.email)
        usuario.activo = False
        usuario = self.repositorio.guardar(usuario)
        return {"mensaje": "Cuenta desactivada correctamente", "usuario": usuario_a_dict(usuario)}

    def eliminar(self, sesion: Sesion):
        usuario = self.repositorio.buscar_por_email(sesion.email)
        if not usuario:
            raise NoEncontrado()
        uid = usuario.uid
        self.repositorio.eliminar(usuario)
        try:
            eliminar_usuario_firebase(uid)
        except Exception:
            pass
        return {"mensaje": "Cuenta eliminada correctamente"}

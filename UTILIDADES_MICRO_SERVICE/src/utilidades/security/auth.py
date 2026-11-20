import logging
from dataclasses import dataclass, field
from typing import Optional

from fastapi import Depends
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from utilidades import errores
from utilidades.clients import usuario_client

log = logging.getLogger("utilidades")
bearer = HTTPBearer(auto_error=False)


@dataclass
class UsuarioActual:
    token: str
    rol: str
    email: Optional[str] = None
    perfil: dict = field(default_factory=dict)

    @property
    def es_admin(self):
        return self.rol == "admin"


def autenticar(token):
    """Valida el token (de Firebase) con GET /users de Usuario, que devuelve el perfil y el rol.
    Si la cuenta está desactivada, Usuario responde 403 y ese 403 llega tal cual."""
    if not usuario_client.configurado():
        raise errores.servicio_no_disponible("Usuario")
    perfil = usuario_client.usuario_del_token(token)
    if not isinstance(perfil, dict) or not perfil.get("email"):
        raise errores.no_autorizado()
    return UsuarioActual(token, perfil.get("rol", "cliente"), perfil["email"].lower(), perfil)


def usuario_actual(credenciales: HTTPAuthorizationCredentials = Depends(bearer)):
    if credenciales is None or not credenciales.credentials.strip():
        raise errores.no_autorizado()
    return autenticar(credenciales.credentials.strip())


def admin_actual(usuario: UsuarioActual = Depends(usuario_actual)):
    if not usuario.es_admin:
        raise errores.acceso_denegado("Acceso denegado (Requiere permisos de Administrador)")
    return usuario


def avisar_si_falta_usuario():
    if not usuario_client.configurado():
        log.warning("USUARIO_URL no está definida: no se puede validar ningún token (las rutas protegidas responden 503).")

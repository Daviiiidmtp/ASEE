import logging
from dataclasses import dataclass, field
from typing import Optional

from fastapi import Depends
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from utilidades import config, errores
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


def _perfil_admin(token):
    return {"id": "admin", "nombre": "Administrador", "apellidos": "Sistema",
            "email": "admin@subsonic.com", "rol": "admin", "activo": True}


def autenticar(token):
    if config.ADMIN_TOKEN and token == config.ADMIN_TOKEN:
        perfil = _perfil_admin(token)
        return UsuarioActual(token, "admin", perfil["email"], perfil)
    if usuario_client.configurado():
        perfil = usuario_client.usuario_del_token(token)
        if not isinstance(perfil, dict) or not perfil.get("email"):
            raise errores.no_autorizado()
        if perfil.get("activo") is False:
            raise errores.acceso_denegado("La cuenta está desactivada")
        return UsuarioActual(token, perfil.get("rol", "cliente"), perfil["email"].lower(), perfil)
    perfil = _perfil_admin(token)
    return UsuarioActual(token, "admin", perfil["email"], perfil)


def usuario_actual(credenciales: HTTPAuthorizationCredentials = Depends(bearer)):
    if credenciales is None or not credenciales.credentials.strip():
        raise errores.no_autorizado()
    return autenticar(credenciales.credentials.strip())


def admin_actual(usuario: UsuarioActual = Depends(usuario_actual)):
    if not usuario.es_admin:
        raise errores.acceso_denegado("Acceso denegado (Requiere permisos de Administrador)")
    return usuario


def avisar_modo_desarrollo():
    if not config.ADMIN_TOKEN and not usuario_client.configurado():
        log.warning("Ni USUARIO_URL ni ADMIN_TOKEN están definidos: cualquier token se acepta como administrador (solo desarrollo).")

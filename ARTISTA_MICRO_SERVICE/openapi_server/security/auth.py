import logging
from functools import wraps

import flask

from openapi_server import config
from openapi_server.clients.remoto import ServicioNoDisponible
from openapi_server.clients.usuario_client import CuentaBloqueada, TokenRechazado, obtener_rol
from openapi_server.models.dto import Mensaje

logger = logging.getLogger(__name__)


def _bearer_token():
    authorization = flask.request.headers.get("Authorization", "")
    if not authorization.startswith("Bearer "):
        return None
    return authorization[7:].strip() or None


def _error(texto, status):
    return Mensaje(texto).to_dict(), status


def _comprobar_admin_en_usuario(token):
    """Devuelve None si el token es de un administrador, o la respuesta de error."""
    try:
        rol = obtener_rol(token)
    except TokenRechazado:
        return _error("No autorizado", 401)
    except CuentaBloqueada:
        return _error("Acceso denegado", 403)
    except ServicioNoDisponible:
        logger.exception("No se pudo validar el token con el microservicio de Usuario")
        return _error("Error interno del servidor", 500)
    if rol != "admin":
        return _error("Acceso denegado", 403)
    return None


def admin_required(function):
    """Solo administradores.

    - 401 si falta el token o Usuario lo rechaza.
    - 403 si el usuario existe pero su rol no es `admin`.
    Modos de validación (por orden):
      1. ADMIN_TOKEN: token fijo, útil en desarrollo y tests.
      2. USUARIO_URL: valida el token contra GET /users de Usuario.
      3. Ninguno configurado: se acepta cualquier Bearer no vacío (solo
         desarrollo local; se avisa en el log al arrancar).
    """

    @wraps(function)
    def wrapper(*args, **kwargs):
        token = _bearer_token()
        if not token:
            return _error("No autorizado", 401)

        admin_token = config.admin_token()
        if admin_token and token == admin_token:
            return function(*args, **kwargs)

        if config.url_servicio("USUARIO_URL"):
            error = _comprobar_admin_en_usuario(token)
            if error:
                return error
        elif admin_token:
            return _error("Acceso denegado", 403)

        return function(*args, **kwargs)

    return wrapper


def warn_if_auth_not_configured():
    if not config.url_servicio("USUARIO_URL") and not config.admin_token():
        logger.warning(
            "Ni USUARIO_URL ni ADMIN_TOKEN están definidos: cualquier token "
            "Bearer se acepta como administrador (solo para desarrollo)."
        )

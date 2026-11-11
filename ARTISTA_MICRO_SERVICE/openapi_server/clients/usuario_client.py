import requests

from openapi_server import config
from openapi_server.clients.remoto import ServicioNoDisponible


class TokenRechazado(Exception):
    """Usuario no reconoce el token (401/404)."""


class CuentaBloqueada(Exception):
    """Usuario responde 403 (por ejemplo, cuenta desactivada)."""


def obtener_rol(token):
    """GET /users en Usuario con el token del cliente y devuelve su `rol`."""
    try:
        respuesta = requests.get(
            f"{config.url_servicio('USUARIO_URL')}/users",
            headers={"Authorization": f"Bearer {token}"},
            timeout=config.REMOTE_TIMEOUT,
        )
    except requests.RequestException as error:
        raise ServicioNoDisponible("USUARIO_URL") from error

    if respuesta.status_code in (401, 404):
        raise TokenRechazado()
    if respuesta.status_code == 403:
        raise CuentaBloqueada()
    if respuesta.status_code != 200:
        raise ServicioNoDisponible(f"USUARIO_URL devolvió {respuesta.status_code}")
    try:
        return respuesta.json().get("rol")
    except (ValueError, AttributeError) as error:
        raise ServicioNoDisponible("USUARIO_URL devolvió un JSON no válido") from error

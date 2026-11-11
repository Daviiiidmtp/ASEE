import requests

from openapi_server import config


class ServicioNoDisponible(Exception):
    """El otro microservicio no responde o devuelve un error inesperado."""


def existe(variable, ruta):
    """True/False si el recurso existe en otro microservicio.

    None si la comprobación no está configurada (variable vacía).
    """
    base = config.url_servicio(variable)
    if not base:
        return None
    try:
        respuesta = requests.get(f"{base}{ruta}", timeout=config.REMOTE_TIMEOUT)
    except requests.RequestException as error:
        raise ServicioNoDisponible(variable) from error
    if respuesta.status_code == 404:
        return False
    if respuesta.status_code == 200:
        return True
    raise ServicioNoDisponible(variable)

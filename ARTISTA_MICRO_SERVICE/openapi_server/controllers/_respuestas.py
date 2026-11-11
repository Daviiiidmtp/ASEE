from functools import wraps

from openapi_server.models.dto import Mensaje
from openapi_server.services.errores import ErrorServicio


def respuesta(resultado, status=200):
    """Convierte un DTO (o una lista de DTO) en la respuesta JSON."""
    if isinstance(resultado, list):
        return [dto.to_dict() for dto in resultado], status
    return resultado.to_dict(), status


def maneja_errores(function):
    """Convierte los errores de los servicios en {"mensaje": ...} con su código HTTP."""

    @wraps(function)
    def wrapper(*args, **kwargs):
        try:
            return function(*args, **kwargs)
        except ErrorServicio as error:
            return Mensaje(error.mensaje).to_dict(), error.status_code

    return wrapper

"""Convierte los errores que genera Connexion en el formato de la especificación.

Connexion responde por su cuenta antes de llegar a los controladores cuando
falta el token (401), la petición no cumple el yaml (400), la ruta no existe
(404)... Por defecto lo hace con {"type", "title", "detail", "status"}; aquí se
cambia por {"mensaje": ...} (esquema Mensaje), igual que el resto de errores.
"""
import json
import logging

from connexion.exceptions import ProblemException
from connexion.lifecycle import ConnexionResponse
from starlette.exceptions import HTTPException

from openapi_server.models.dto import Mensaje

logger = logging.getLogger(__name__)

MENSAJES = {
    400: "Solicitud incorrecta",
    401: "No autorizado",
    403: "Acceso denegado",
    404: "Recurso no encontrado",
    405: "Método no permitido",
    500: "Error interno del servidor",
}


def _respuesta(status, texto=None):
    if status == 415:
        # La especificación no contempla 415: un cuerpo que no es JSON es una solicitud incorrecta.
        status, texto = 400, f"{MENSAJES[400]}: el cuerpo debe enviarse como application/json"
    mensaje = texto or MENSAJES.get(status, "Error")
    return ConnexionResponse(
        status_code=status,
        content_type="application/json",
        body=json.dumps(Mensaje(mensaje).to_dict(), ensure_ascii=False),
    )


def _problema(_request, error: ProblemException):
    texto = None
    if error.status == 400 and error.detail:
        # Primera línea del detalle de la validación, p. ej. "'abc' is not of type 'integer'"
        texto = f"{MENSAJES[400]}: {str(error.detail).splitlines()[0]}"
    return _respuesta(error.status, texto)


def _http(_request, error: HTTPException):
    return _respuesta(error.status_code)


def _no_controlado(_request, error: Exception):
    logger.exception("Error no controlado", exc_info=error)
    return _respuesta(500)


def registrar_manejadores(app):
    app.add_error_handler(ProblemException, _problema)
    app.add_error_handler(HTTPException, _http)
    app.add_error_handler(Exception, _no_controlado)

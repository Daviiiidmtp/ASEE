"""DTO del microservicio de artistas.

Un DTO por cada esquema de components/schemas de
OpenApi/ARTISTAS_MICROSERVICE.yaml, con el mismo nombre y los mismos campos.
"""
from openapi_server.models.dto.artista import Artista
from openapi_server.models.dto.artista_registrado_response import ArtistaRegistradoResponse
from openapi_server.models.dto.artista_request import ArtistaRequest
from openapi_server.models.dto.cancion import Cancion
from openapi_server.models.dto.cancion_request import CancionRequest
from openapi_server.models.dto.horario import Horario
from openapi_server.models.dto.horario_request import HorarioRequest
from openapi_server.models.dto.mensaje import Mensaje

__all__ = [
    "Artista",
    "ArtistaRegistradoResponse",
    "ArtistaRequest",
    "Cancion",
    "CancionRequest",
    "Horario",
    "HorarioRequest",
    "Mensaje",
]

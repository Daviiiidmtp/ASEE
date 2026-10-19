import flask
from typing import Dict
from typing import Tuple
from typing import Union

from openapi_server.models.actualizar_artista200_response import ActualizarArtista200Response  # noqa: E501
from openapi_server.models.artista import Artista  # noqa: E501
from openapi_server.models.artista_request import ArtistaRequest  # noqa: E501
from openapi_server.models.eliminar_artista200_response import EliminarArtista200Response  # noqa: E501
from openapi_server.models.registrar_artista201_response import RegistrarArtista201Response  # noqa: E501
from openapi_server import util


def actualizar_artista(id_artista, body):  # noqa: E501
    """Actualiza los datos de un artista existente. Solo administradores.

    Actualiza un artista propiedad del microservicio de Artista.  Antes de modificarlo, Artista consulta al microservicio de Usuario mediante GET /users para validar la identidad y el rol de administrador.  Se trata de una COMUNICACIÓN SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  # noqa: E501

    :param id_artista: ID del artista a actualizar
    :type id_artista: int
    :param artista_request: Objeto con los datos del artista a actualizar.
    :type artista_request: dict | bytes

    :rtype: Union[ActualizarArtista200Response, Tuple[ActualizarArtista200Response, int], Tuple[ActualizarArtista200Response, int, Dict[str, str]]
    """
    artista_request = body
    if flask.request.is_json:
        artista_request = ArtistaRequest.from_dict(flask.request.get_json())  # noqa: E501
    return 'do some magic!'


def eliminar_artista(id_artista):  # noqa: E501
    """Elimina un artista existente. Solo administradores.

    Elimina un artista propiedad del microservicio de Artista.  Antes de borrarlo, Artista consulta al microservicio de Usuario mediante GET /users para validar la identidad y el rol de administrador.  Se trata de una COMUNICACIÓN SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  # noqa: E501

    :param id_artista: ID del artista a eliminar
    :type id_artista: int

    :rtype: Union[EliminarArtista200Response, Tuple[EliminarArtista200Response, int], Tuple[EliminarArtista200Response, int, Dict[str, str]]
    """
    return 'do some magic!'


def obtener_artista_por_id(id_artista):  # noqa: E501
    """Obtiene un artista por su ID.

    Consulta un artista propiedad del microservicio de Artista. Esta lectura es pública y no requiere invocar otro microservicio, porque los datos del artista están almacenados directamente en su dominio.  # noqa: E501

    :param id_artista: ID del artista a obtener
    :type id_artista: int

    :rtype: Union[Artista, Tuple[Artista, int], Tuple[Artista, int, Dict[str, str]]
    """
    return 'do some magic!'


def obtener_artistas():  # noqa: E501
    """Listado público de artistas registrados en el sistema.

    Consulta el catálogo de artistas propiedad del microservicio de Artista. Esta información es pública y no requiere autenticación porque forma parte del contenido general del festival.  # noqa: E501


    :rtype: Union[List[Artista], Tuple[List[Artista], int], Tuple[List[Artista], int, Dict[str, str]]
    """
    return 'do some magic!'


def registrar_artista(body):  # noqa: E501
    """Añade un nuevo artista. Solo administradores.

    Registra un artista en el microservicio de Artista.  Antes de crearlo, Artista consulta al microservicio de Usuario mediante GET /users para validar la identidad y el rol de administrador.  Se trata de una COMUNICACIÓN SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  # noqa: E501

    :param artista_request: Objeto con los datos del artista a registrar.
    :type artista_request: dict | bytes

    :rtype: Union[RegistrarArtista201Response, Tuple[RegistrarArtista201Response, int], Tuple[RegistrarArtista201Response, int, Dict[str, str]]
    """
    artista_request = body
    if flask.request.is_json:
        artista_request = ArtistaRequest.from_dict(flask.request.get_json())  # noqa: E501
    return 'do some magic!'

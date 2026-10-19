import flask
from typing import Dict
from typing import Tuple
from typing import Union

from openapi_server.models.cancion import Cancion  # noqa: E501
from openapi_server.models.cancion_request import CancionRequest  # noqa: E501
from openapi_server.models.eliminar_cancion200_response import EliminarCancion200Response  # noqa: E501
from openapi_server import util


def actualizar_cancion(id_cancion, body):  # noqa: E501
    """Actualiza los datos de una canción existente. Solo administradores.

    Actualiza una canción propiedad del microservicio de Artista.  Antes de modificarla, Artista consulta al microservicio de Usuario mediante GET /users para validar la identidad y el rol de administrador.  Se trata de una COMUNICACIÓN SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  # noqa: E501

    :param id_cancion: ID de la canción a actualizar
    :type id_cancion: int
    :param cancion_request: Objeto con los datos de la canción a actualizar.
    :type cancion_request: dict | bytes

    :rtype: Union[Cancion, Tuple[Cancion, int], Tuple[Cancion, int, Dict[str, str]]
    """
    cancion_request = body
    if flask.request.is_json:
        cancion_request = CancionRequest.from_dict(flask.request.get_json())  # noqa: E501
    return 'do some magic!'


def eliminar_cancion(id_cancion):  # noqa: E501
    """Elimina una canción existente. Solo administradores.

    Elimina una canción propiedad del microservicio de Artista.  Antes de borrarla, Artista consulta al microservicio de Usuario mediante GET /users para validar la identidad y el rol de administrador.  Se trata de una COMUNICACIÓN SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  # noqa: E501

    :param id_cancion: ID de la canción a eliminar
    :type id_cancion: int

    :rtype: Union[EliminarCancion200Response, Tuple[EliminarCancion200Response, int], Tuple[EliminarCancion200Response, int, Dict[str, str]]
    """
    return 'do some magic!'


def obtener_cancion_por_id(id_cancion):  # noqa: E501
    """Obtiene una canción por su ID.

    Consulta una canción propiedad del microservicio de Artista. Es una lectura pública del catálogo musical del festival.  # noqa: E501

    :param id_cancion: ID de la canción a obtener
    :type id_cancion: int

    :rtype: Union[Cancion, Tuple[Cancion, int], Tuple[Cancion, int, Dict[str, str]]
    """
    return 'do some magic!'


def obtener_canciones():  # noqa: E501
    """Listado público de canciones registradas.

    Consulta el catálogo musical de Artista. Esta información es pública porque forma parte del repertorio y la promoción del festival.  # noqa: E501


    :rtype: Union[List[Cancion], Tuple[List[Cancion], int], Tuple[List[Cancion], int, Dict[str, str]]
    """
    return 'do some magic!'


def obtener_canciones_por_artista(id_artista):  # noqa: E501
    """Listado público de las canciones de un artista.

    Consulta las canciones pertenecientes a un artista, propiedad del microservicio de Artista. Es una lectura pública del catálogo del artista.  # noqa: E501

    :param id_artista: ID del artista
    :type id_artista: int

    :rtype: Union[List[Cancion], Tuple[List[Cancion], int], Tuple[List[Cancion], int, Dict[str, str]]
    """
    return 'do some magic!'


def registrar_cancion(body):  # noqa: E501
    """Añade una nueva canción a un artista. Solo administradores.

    Registra una canción en el dominio de Artista.  Antes de crearlo, Artista consulta al microservicio de Usuario mediante GET /users para validar la identidad y el rol de administrador.  Se trata de una COMUNICACIÓN SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  # noqa: E501

    :param cancion_request: Objeto con los datos de la cancion a registrar.
    :type cancion_request: dict | bytes

    :rtype: Union[Cancion, Tuple[Cancion, int], Tuple[Cancion, int, Dict[str, str]]
    """
    cancion_request = body
    if flask.request.is_json:
        cancion_request = CancionRequest.from_dict(flask.request.get_json())  # noqa: E501
    return 'do some magic!'

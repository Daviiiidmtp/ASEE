import flask
from typing import Dict
from typing import Tuple
from typing import Union

from openapi_server.models.eliminar_horario200_response import EliminarHorario200Response  # noqa: E501
from openapi_server.models.horario import Horario  # noqa: E501
from openapi_server.models.horario_request import HorarioRequest  # noqa: E501
from openapi_server import util


def actualizar_horario(id_horario, body):  # noqa: E501
    """Actualiza los datos de un horario existente. Solo administradores.

    Actualiza un horario propiedad del microservicio de Artista.  Antes de modificarlo, Artista valida la identidad y el rol de administrador consultando al microservicio de Usuario mediante GET /users. También puede verificar la existencia del festival y el espacio consultando a Eventos y Espacios.  Comunicación SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  Artista -&gt; Eventos -&gt; GET /festivales/{id_festival}  Artista -&gt; Espacios -&gt; GET /espacios/{id_espacio}  # noqa: E501

    :param id_horario: ID del horario a actualizar
    :type id_horario: int
    :param horario_request: Objeto con los datos del horario a actualizar.
    :type horario_request: dict | bytes

    :rtype: Union[Horario, Tuple[Horario, int], Tuple[Horario, int, Dict[str, str]]
    """
    horario_request = body
    if flask.request.is_json:
        horario_request = HorarioRequest.from_dict(flask.request.get_json())  # noqa: E501
    return 'do some magic!'


def eliminar_horario(id_horario):  # noqa: E501
    """Elimina un horario existente. Solo administradores.

    Elimina un horario propiedad del microservicio de Artista.  Antes de borrarlo, Artista valida la identidad y el rol de administrador consultando al microservicio de Usuario mediante GET /users.  Se trata de una COMUNICACIÓN SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  # noqa: E501

    :param id_horario: ID del horario a eliminar
    :type id_horario: int

    :rtype: Union[EliminarHorario200Response, Tuple[EliminarHorario200Response, int], Tuple[EliminarHorario200Response, int, Dict[str, str]]
    """
    return 'do some magic!'


def obtener_horario_por_id(id_horario):  # noqa: E501
    """Obtiene un horario por su ID.

    Consulta un horario concreto de la programación del festival. Es una lectura pública de la cartelera del evento, aunque el cliente puede completar la información con otros dominios si necesita detalles adicionales del espacio o del festival.  # noqa: E501

    :param id_horario: ID del horario a obtener
    :type id_horario: int

    :rtype: Union[Horario, Tuple[Horario, int], Tuple[Horario, int, Dict[str, str]]
    """
    return 'do some magic!'


def obtener_horarios(id_festival=None, id_artista=None):  # noqa: E501
    """Listado público de horarios del cartelera del festival.

    Consulta la programación de artistas y espacios del festival. Es una lectura pública del catálogo del evento, pero este microservicio puede complementar la información consultando a Eventos y Espacios para completar festival y ubicación.  Se trata de una COMUNICACIÓN SÍNCRONA de tipo CONSULTA:  Artista -&gt; Eventos -&gt; GET /festivales  Artista -&gt; Espacios -&gt; GET /espacios  # noqa: E501

    :param id_festival: ID del festival para filtrar los horarios
    :type id_festival: int
    :param id_artista: ID del artista para filtrar los horarios
    :type id_artista: int

    :rtype: Union[List[Horario], Tuple[List[Horario], int], Tuple[List[Horario], int, Dict[str, str]]
    """
    return 'do some magic!'


def registrar_horario(body):  # noqa: E501
    """Registra un nuevo horario (cartelera). Solo administradores.

    Registra un horario en el microservicio de Artista.  Antes de crearlo, Artista valida la identidad y el rol de administrador consultando al microservicio de Usuario mediante GET /users. Además, puede comprobar la existencia del festival y del espacio con llamadas a Eventos y Espacios.  Comunicación SÍNCRONA de tipo CONSULTA:  Artista -&gt; Usuario -&gt; GET /users  Artista -&gt; Eventos -&gt; GET /festivales/{id_festival}  Artista -&gt; Espacios -&gt; GET /espacios/{id_espacio}  # noqa: E501

    :param horario_request: Objeto con los datos del horario a registrar.
    :type horario_request: dict | bytes

    :rtype: Union[Horario, Tuple[Horario, int], Tuple[Horario, int, Dict[str, str]]
    """
    horario_request = body
    if flask.request.is_json:
        horario_request = HorarioRequest.from_dict(flask.request.get_json())  # noqa: E501
    return 'do some magic!'

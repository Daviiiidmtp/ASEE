import unittest

from flask import json

from openapi_server.models.eliminar_horario200_response import EliminarHorario200Response  # noqa: E501
from openapi_server.models.horario import Horario  # noqa: E501
from openapi_server.models.horario_request import HorarioRequest  # noqa: E501
from openapi_server.test import BaseTestCase


class TestHorarioController(BaseTestCase):
    """HorarioController integration test stubs"""

    def test_actualizar_horario(self):
        """Test case for actualizar_horario

        Actualiza los datos de un horario existente. Solo administradores.
        """
        horario_request = {"id_festival":1,"id_espacio":"espacio-001","id_artista":1,"stage":"Main Stage","hora":"19:30"}
        headers = { 
            'Accept': 'application/json',
            'Content-Type': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/horarios/{id_horario}'.format(id_horario=56),
            method='PUT',
            headers=headers,
            data=json.dumps(horario_request),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_eliminar_horario(self):
        """Test case for eliminar_horario

        Elimina un horario existente. Solo administradores.
        """
        headers = { 
            'Accept': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/horarios/{id_horario}'.format(id_horario=56),
            method='DELETE',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_obtener_horario_por_id(self):
        """Test case for obtener_horario_por_id

        Obtiene un horario por su ID.
        """
        headers = { 
            'Accept': 'application/json',
        }
        response = self.client.open(
            '/api/horarios/{id_horario}'.format(id_horario=56),
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_obtener_horarios(self):
        """Test case for obtener_horarios

        Listado público de horarios del cartelera del festival.
        """
        query_string = [('id_festival', 56),
                        ('id_artista', 56)]
        headers = { 
            'Accept': 'application/json',
        }
        response = self.client.open(
            '/api/horarios',
            method='GET',
            headers=headers,
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_registrar_horario(self):
        """Test case for registrar_horario

        Registra un nuevo horario (cartelera). Solo administradores.
        """
        horario_request = {"id_festival":1,"id_espacio":"espacio-001","id_artista":1,"stage":"Main Stage","hora":"19:30"}
        headers = { 
            'Accept': 'application/json',
            'Content-Type': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/horarios',
            method='POST',
            headers=headers,
            data=json.dumps(horario_request),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))


if __name__ == '__main__':
    unittest.main()

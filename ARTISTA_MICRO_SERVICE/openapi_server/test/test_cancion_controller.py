import unittest

from flask import json

from openapi_server.models.cancion import Cancion  # noqa: E501
from openapi_server.models.cancion_request import CancionRequest  # noqa: E501
from openapi_server.models.eliminar_cancion200_response import EliminarCancion200Response  # noqa: E501
from openapi_server.test import BaseTestCase


class TestCancionController(BaseTestCase):
    """CancionController integration test stubs"""

    def test_actualizar_cancion(self):
        """Test case for actualizar_cancion

        Actualiza los datos de una canción existente. Solo administradores.
        """
        cancion_request = {"titulo":"titulo","videoId":"videoId","url":"url","id_artista":0}
        headers = { 
            'Accept': 'application/json',
            'Content-Type': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/canciones/{id_cancion}'.format(id_cancion=56),
            method='PUT',
            headers=headers,
            data=json.dumps(cancion_request),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_eliminar_cancion(self):
        """Test case for eliminar_cancion

        Elimina una canción existente. Solo administradores.
        """
        headers = { 
            'Accept': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/canciones/{id_cancion}'.format(id_cancion=56),
            method='DELETE',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_obtener_cancion_por_id(self):
        """Test case for obtener_cancion_por_id

        Obtiene una canción por su ID.
        """
        headers = { 
            'Accept': 'application/json',
        }
        response = self.client.open(
            '/api/canciones/{id_cancion}'.format(id_cancion=56),
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_obtener_canciones(self):
        """Test case for obtener_canciones

        Listado público de canciones registradas.
        """
        headers = { 
            'Accept': 'application/json',
        }
        response = self.client.open(
            '/api/canciones',
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_obtener_canciones_por_artista(self):
        """Test case for obtener_canciones_por_artista

        Listado público de las canciones de un artista.
        """
        headers = { 
            'Accept': 'application/json',
        }
        response = self.client.open(
            '/api/artistas/{id_artista}/canciones'.format(id_artista=56),
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_registrar_cancion(self):
        """Test case for registrar_cancion

        Añade una nueva canción a un artista. Solo administradores.
        """
        cancion_request = {"titulo":"titulo","videoId":"videoId","url":"url","id_artista":0}
        headers = { 
            'Accept': 'application/json',
            'Content-Type': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/canciones',
            method='POST',
            headers=headers,
            data=json.dumps(cancion_request),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))


if __name__ == '__main__':
    unittest.main()

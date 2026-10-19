import unittest

from flask import json

from openapi_server.models.actualizar_artista200_response import ActualizarArtista200Response  # noqa: E501
from openapi_server.models.artista import Artista  # noqa: E501
from openapi_server.models.artista_request import ArtistaRequest  # noqa: E501
from openapi_server.models.eliminar_artista200_response import EliminarArtista200Response  # noqa: E501
from openapi_server.models.registrar_artista201_response import RegistrarArtista201Response  # noqa: E501
from openapi_server.test import BaseTestCase


class TestArtistaController(BaseTestCase):
    """ArtistaController integration test stubs"""

    def test_actualizar_artista(self):
        """Test case for actualizar_artista

        Actualiza los datos de un artista existente. Solo administradores.
        """
        artista_request = {"nombre":"nombre","imgUrl":"imgUrl","redes_sociales":["redes_sociales","redes_sociales"],"genero_musical":["genero_musical","genero_musical"]}
        headers = { 
            'Accept': 'application/json',
            'Content-Type': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/artistas/{id_artista}'.format(id_artista=56),
            method='PUT',
            headers=headers,
            data=json.dumps(artista_request),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_eliminar_artista(self):
        """Test case for eliminar_artista

        Elimina un artista existente. Solo administradores.
        """
        headers = { 
            'Accept': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/artistas/{id_artista}'.format(id_artista=56),
            method='DELETE',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_obtener_artista_por_id(self):
        """Test case for obtener_artista_por_id

        Obtiene un artista por su ID.
        """
        headers = { 
            'Accept': 'application/json',
        }
        response = self.client.open(
            '/api/artistas/{id_artista}'.format(id_artista=56),
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_obtener_artistas(self):
        """Test case for obtener_artistas

        Listado público de artistas registrados en el sistema.
        """
        headers = { 
            'Accept': 'application/json',
        }
        response = self.client.open(
            '/api/artistas',
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_registrar_artista(self):
        """Test case for registrar_artista

        Añade un nuevo artista. Solo administradores.
        """
        artista_request = {"nombre":"nombre","imgUrl":"imgUrl","redes_sociales":["redes_sociales","redes_sociales"],"genero_musical":["genero_musical","genero_musical"]}
        headers = { 
            'Accept': 'application/json',
            'Content-Type': 'application/json',
            'Authorization': 'Bearer special-key',
        }
        response = self.client.open(
            '/api/artistas',
            method='POST',
            headers=headers,
            data=json.dumps(artista_request),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))


if __name__ == '__main__':
    unittest.main()

"""Utilidades de test.

Connexion no se usa en los tests: se monta una app Flask mínima que registra
cada operación del contrato (openapi.yaml) en la función indicada por su
`operationId` / `x-openapi-router-controller`. Así se prueba la lógica de los
controladores y que el contrato y el código siguen sincronizados.
"""
import importlib
import os
import re
import tempfile
import unittest
from pathlib import Path

import yaml
from flask import Flask, request

SPEC = Path(__file__).resolve().parents[1] / "openapi" / "openapi.yaml"
ADMIN = {"Authorization": "Bearer admin-token"}


def build_app():
    spec = yaml.safe_load(SPEC.read_text(encoding="utf-8"))
    app = Flask(__name__)
    for path, methods in spec["paths"].items():
        flask_path = "/api" + re.sub(r"{(\w+)}", r"<int:\1>", path)
        for method, operation in methods.items():
            module = importlib.import_module(operation["x-openapi-router-controller"])
            function = getattr(module, operation["operationId"])
            has_body = "requestBody" in operation
            query = [p["name"] for p in operation.get("parameters", []) if p["in"] == "query"]

            def view(_f=function, _body=has_body, _q=query, **path_args):
                kwargs = dict(path_args)
                if _body:
                    kwargs["body"] = request.get_json(silent=True)
                for name in _q:
                    if request.args.get(name) is not None:
                        kwargs[name] = request.args.get(name, type=int)
                return _f(**kwargs)

            app.add_url_rule(flask_path, f"{method}:{operation['operationId']}",
                             view, methods=[method.upper()])
    return app


class BaseTestCase(unittest.TestCase):
    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self._env = dict(os.environ)
        os.environ["ARTISTAS_DATABASE"] = os.path.join(self._dir.name, "test.db")
        for var in ("USUARIO_URL", "EVENTOS_URL", "ESPACIOS_URL", "ARTISTAS_DATABASE_URL"):
            os.environ.pop(var, None)
        os.environ["ADMIN_TOKEN"] = "admin-token"
        from openapi_server import database
        database.crear_tablas()
        self.client = build_app().test_client()

    def tearDown(self):
        os.environ.clear()
        os.environ.update(self._env)
        self._dir.cleanup()

    def create_artist(self, nombre="Tiësto", **extra):
        response = self.client.post("/api/artistas", json={"nombre": nombre, **extra}, headers=ADMIN)
        self.assertEqual(response.status_code, 201, response.get_data(as_text=True))
        return response.get_json()["id_artista"]


class FakeResponse:
    """Respuesta simulada de otro microservicio (Usuario, Eventos o Espacios)."""

    def __init__(self, status, payload=None):
        self.status_code = status
        self._payload = payload or {}

    def json(self):
        return self._payload


class ApiTestCase(unittest.TestCase):
    """Prueba la API completa con Connexion, igual que al arrancar el servicio.

    A diferencia de BaseTestCase, aquí Connexion valida las peticiones y cada
    respuesta contra openapi.yaml, y los errores pasan por _errores_http.
    """

    @classmethod
    def setUpClass(cls):
        from openapi_server.app import crear_app
        cls.client = crear_app(validar_respuestas=True).test_client()

    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self._env = dict(os.environ)
        os.environ["ARTISTAS_DATABASE"] = os.path.join(self._dir.name, "test.db")
        for var in ("USUARIO_URL", "EVENTOS_URL", "ESPACIOS_URL", "ARTISTAS_DATABASE_URL"):
            os.environ.pop(var, None)
        os.environ["ADMIN_TOKEN"] = "admin-token"
        from openapi_server import database
        database.crear_tablas()

    def tearDown(self):
        os.environ.clear()
        os.environ.update(self._env)
        self._dir.cleanup()

    def assertMensaje(self, response, status):
        """Comprueba el código y que el cuerpo sea el esquema Mensaje: {"mensaje": "..."}."""
        self.assertEqual(response.status_code, status, response.text)
        cuerpo = response.json()
        self.assertEqual(list(cuerpo), ["mensaje"])
        self.assertIsInstance(cuerpo["mensaje"], str)
        return cuerpo["mensaje"]

    def crear_artista(self, nombre="Tiësto", **extra):
        r = self.client.post("/api/artistas", json={"nombre": nombre, **extra}, headers=ADMIN)
        self.assertEqual(r.status_code, 201, r.text)
        return r.json()["id_artista"]

    def crear_cancion(self, id_artista, titulo="Adagio for Strings", **extra):
        r = self.client.post("/api/canciones", headers=ADMIN,
                             json={"titulo": titulo, "id_artista": id_artista, **extra})
        self.assertEqual(r.status_code, 201, r.text)
        return r.json()["id_cancion"]

    def crear_horario(self, id_artista, **extra):
        datos = {"id_festival": 1, "id_espacio": "espacio-001", "id_artista": id_artista,
                 "stage": "Main Stage", "hora": "19:30", **extra}
        r = self.client.post("/api/horarios", json=datos, headers=ADMIN)
        self.assertEqual(r.status_code, 201, r.text)
        return r.json()["id_horario"]

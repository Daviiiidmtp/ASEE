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
        for var in ("USUARIO_URL", "EVENTOS_URL", "ESPACIOS_URL"):
            os.environ.pop(var, None)
        os.environ["ADMIN_TOKEN"] = "admin-token"
        from openapi_server import persistence
        persistence.initialize_database()
        self.client = build_app().test_client()

    def tearDown(self):
        os.environ.clear()
        os.environ.update(self._env)
        self._dir.cleanup()

    def create_artist(self, nombre="Tiësto", **extra):
        response = self.client.post("/api/artistas", json={"nombre": nombre, **extra}, headers=ADMIN)
        self.assertEqual(response.status_code, 201, response.get_data(as_text=True))
        return response.get_json()["id_artista"]

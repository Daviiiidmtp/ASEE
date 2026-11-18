import os
import sys
from pathlib import Path

for variable in ("USUARIO_URL", "EVENTOS_URL", "ARTISTAS_URL", "ESPACIOS_URL", "SERVICE_TOKEN"):
    os.environ[variable] = ""
os.environ["ADMIN_TOKEN"] = "admin-test"
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "src"))

import mongomock
import pytest
from fastapi.testclient import TestClient

from utilidades import config, database
from utilidades.clients import usuario_client
from utilidades.main import app

ADMIN = {"Authorization": "Bearer admin-test"}

USUARIOS = {
    "token-ana": {"id": "1", "nombre": "Ana", "apellidos": "López", "email": "ana@test.com",
                  "rol": "cliente", "activo": True},
    "token-luis": {"id": "2", "nombre": "Luis", "apellidos": "Pérez", "email": "luis@test.com",
                   "rol": "cliente", "activo": True},
    "token-baja": {"id": "3", "nombre": "Eva", "apellidos": "Gil", "email": "eva@test.com",
                   "rol": "cliente", "activo": False},
}


def cabecera(token):
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture
def client(monkeypatch):
    database.usar_db(mongomock.MongoClient(tz_aware=True)["utilidades_test"])
    monkeypatch.setattr(usuario_client, "configurado", lambda: True)
    monkeypatch.setattr(usuario_client, "usuario_del_token", lambda token: USUARIOS.get(token))
    monkeypatch.setattr(config, "SERVICE_TOKEN", "admin-test")
    with TestClient(app) as cliente:
        yield cliente

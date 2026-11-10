import os
import sys
from pathlib import Path

os.environ["AUTH_DEV"] = "1"
os.environ["USUARIO_DATABASE_URL"] = "sqlite:///" + str(Path(__file__).parent / "test_usuarios.db")
os.environ["ADMIN_EMAILS"] = "admin@subsonic.com"
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "src"))

import pytest
from fastapi.testclient import TestClient

from openapi_server.database import Base, crear_tablas, engine
from openapi_server.main import app


@pytest.fixture
def client():
    Base.metadata.drop_all(engine)
    crear_tablas()
    with TestClient(app) as cliente:
        yield cliente


def cabecera(email):
    return {"Authorization": f"Bearer {email}"}


def registrar(client, email, rol=None, nombre="Ana", apellidos="López"):
    cuerpo = {"nombre": nombre, "apellidos": apellidos, "email": email}
    if rol:
        cuerpo["rol"] = rol
    return client.post("/api/users", json=cuerpo, headers=cabecera(email))

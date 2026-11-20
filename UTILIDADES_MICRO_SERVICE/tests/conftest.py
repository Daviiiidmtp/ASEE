import os
import sys
from pathlib import Path

for variable in ("USUARIO_URL", "EVENTOS_URL", "ARTISTAS_URL"):
    os.environ[variable] = ""
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "src"))

import mongomock
import pytest
from fastapi.testclient import TestClient

from utilidades import database, errores
from utilidades.clients import usuario_client
from utilidades.main import app

ADMIN = {"Authorization": "Bearer token-admin"}

# Perfiles como los devuelve GET /users de Usuario (sin campo activo)
USUARIOS = {
    "token-admin": {"id": "3", "nombre": "Jose", "apellidos": "Nogales", "email": "admin@test.com", "rol": "admin"},
    "token-ana": {"id": "1", "nombre": "Ana", "apellidos": "López", "email": "ana@test.com", "rol": "cliente"},
    "token-luis": {"id": "2", "nombre": "Luis", "apellidos": "Pérez", "email": "luis@test.com", "rol": "cliente"},
}
# Cuenta desactivada: Usuario responde 403
DESACTIVADA = "token-baja"


def usuario_del_token(token):
    if token == DESACTIVADA:
        raise errores.acceso_denegado("La cuenta está desactivada")
    return USUARIOS.get(token)


def cabecera(token):
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture
def client(monkeypatch):
    database.usar_db(mongomock.MongoClient(tz_aware=True)["utilidades_test"])
    monkeypatch.setattr(usuario_client, "configurado", lambda: True)
    monkeypatch.setattr(usuario_client, "usuario_del_token", usuario_del_token)
    with TestClient(app) as cliente:
        yield cliente

import pytest
from conftest import ADMIN, cabecera

from utilidades import errores
from utilidades.clients import artista_client, espacios_client, eventos_client, usuario_client

FESTIVALES = [
    {"id_festival": 1, "nombre_evento": "Subsonic Belgium"},
    {"id_festival": 2, "nombre_evento": "Subsonic Japan"},
]
ENTRADAS = [
    {"id_festival": 1, "precio": 199.0, "estado": "activa"},
    {"id_festival": 1, "precio": 99.5, "estado": "cancelacion_solicitada"},
    {"id_festival": 1, "precio": 50.0, "estado": "cancelada"},
    {"id_festival": 2, "precio": 300.0, "estado": "activa"},
]


@pytest.fixture
def remotos(monkeypatch):
    monkeypatch.setattr(eventos_client, "festivales", lambda: FESTIVALES)
    monkeypatch.setattr(eventos_client, "entradas", lambda token: ENTRADAS)
    monkeypatch.setattr(artista_client, "artistas", lambda: [{"id_artista": 1}, {"id_artista": 2}, {"id_artista": 3}])
    monkeypatch.setattr(artista_client, "horarios", lambda: [
        {"stage": "Main Stage"}, {"stage": "main stage"}, {"stage": "Techno Tent"}])
    monkeypatch.setattr(espacios_client, "espacios", lambda: [{"id": 10}, {"id": 11}])
    alquileres = {
        10: [{"proveedor_id": "prov@test.com", "estado": "confirmado"},
             {"proveedor_id": "baja@test.com", "estado": "pendiente"}],
        11: [{"proveedor_id": "otro@test.com", "estado": "cancelado"},
             {"proveedor_id": "7", "estado": "confirmado"}],
    }
    monkeypatch.setattr(espacios_client, "alquileres_de_espacio", lambda id_espacio, token: alquileres[id_espacio])
    monkeypatch.setattr(usuario_client, "proveedores", lambda token: [
        {"email": "prov@test.com", "estado": "activo"},
        {"email": "baja@test.com", "estado": "inactivo"},
        {"email": "otro@test.com", "estado": "activo"},
        {"id": "7", "email": "porid@test.com", "estado": "activo"},
    ])


def test_festivales_es_publico(client, remotos):
    r = client.get("/api/estadisticas/festivales")
    assert r.status_code == 200
    assert r.json() == [{"numero_de_festivales": 2, "numero_de_artistas": 3,
                         "numero_de_asistentes": 3, "numero_de_escenarios": 2}]


def test_festivales_sin_servicios_configurados(client):
    r = client.get("/api/estadisticas/festivales")
    assert r.status_code == 200
    assert r.json()[0]["numero_de_festivales"] == 0


def test_eventos(client, remotos):
    r = client.get("/api/estadisticas/eventos", headers=ADMIN)
    assert r.status_code == 200
    assert r.json() == [
        {"id_festival": 1, "evento_correspondiente": "Subsonic Belgium",
         "volumen_de_visitas": 2, "volumen_de_ventas_e_ingresos": 299},
        {"id_festival": 2, "evento_correspondiente": "Subsonic Japan",
         "volumen_de_visitas": 1, "volumen_de_ventas_e_ingresos": 300},
    ]


def test_administrativas(client, remotos):
    r = client.get("/api/estadisticas/administrativas", headers=ADMIN)
    assert r.status_code == 200
    assert r.json() == [{"volumen_de_visitas": 3, "volumen_de_ventas_e_ingresos": 599,
                         "proveedores_activos": 2, "eventos_registrados": 2}]


def test_generales_y_por_id(client, remotos):
    r = client.get("/api/estadisticas", headers=ADMIN)
    assert r.status_code == 200
    assert len(r.json()) == 3
    assert r.json()[0]["volumen_de_ventas_e_ingresos"] == 599
    total = client.get("/api/estadisticas/total", headers=ADMIN)
    assert total.status_code == 200
    assert total.json()["evento_correspondiente"] == "Todos los festivales"
    festival = client.get("/api/estadisticas/2", headers=ADMIN)
    assert festival.json()["evento_correspondiente"] == "Subsonic Japan"


def test_estadistica_inexistente(client):
    assert client.get("/api/estadisticas/999", headers=ADMIN).status_code == 404


def test_requiere_token(client):
    assert client.get("/api/estadisticas/eventos").status_code == 401


def test_token_invalido(client):
    assert client.get("/api/estadisticas/eventos", headers=cabecera("falso")).status_code == 401


def test_requiere_admin(client, remotos):
    assert client.get("/api/estadisticas/administrativas", headers=cabecera("token-ana")).status_code == 403


def test_servicio_caido(client, monkeypatch):
    def caido():
        raise errores.servicio_no_disponible("Eventos")
    monkeypatch.setattr(eventos_client, "festivales", caido)
    r = client.get("/api/estadisticas/eventos", headers=ADMIN)
    assert r.status_code == 503
    assert "Eventos" in r.json()["mensaje"]


def test_festival_sin_entradas(client, monkeypatch):
    monkeypatch.setattr(eventos_client, "festivales", lambda: [{"id_festival": 7, "nombre_evento": "Vacío"}])
    monkeypatch.setattr(eventos_client, "entradas", lambda token: [])
    r = client.get("/api/estadisticas/eventos", headers=ADMIN)
    assert r.status_code == 200
    assert r.json()[0]["volumen_de_ventas_e_ingresos"] == 0

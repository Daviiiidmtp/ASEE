import pytest
from conftest import ADMIN, cabecera

from utilidades import errores
from utilidades.clients import artista_client, eventos_client, usuario_client

FESTIVALES = [
    {"id_festival": 1, "nombre_evento": "Subsonic Belgium", "entradas_vendidas": 2},
    {"id_festival": 2, "nombre_evento": "Subsonic Japan", "entradas_vendidas": 1},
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
    # Resumen de GET /users/proveedores: activo con alquileres, inactivo, activo sin alquileres activos
    monkeypatch.setattr(usuario_client, "proveedores", lambda token: [
        {"id": "2", "email": "prov@test.com", "estado": "activo", "alquileres_activos": 2},
        {"id": "4", "email": "baja@test.com", "estado": "inactivo", "alquileres_activos": 1},
        {"id": "5", "email": "otro@test.com", "estado": "activo", "alquileres_activos": 0},
        {"id": "7", "email": "porid@test.com", "estado": "activo", "alquileres_activos": 1},
    ])


def test_festivales_es_publico(client, remotos):
    r = client.get("/api/estadisticas/festivales")
    assert r.status_code == 200
    assert r.json() == [{"numero_de_festivales": 2, "numero_de_artistas": 3,
                         "numero_de_asistentes": 3, "numero_de_escenarios": 2}]


def test_festivales_no_lee_las_entradas(client, remotos, monkeypatch):
    # Es pública: los asistentes salen de entradas_vendidas, sin pedir las entradas a Eventos
    def no_llamar(token):
        raise AssertionError("no debe pedir las entradas")
    monkeypatch.setattr(eventos_client, "entradas", no_llamar)
    assert client.get("/api/estadisticas/festivales").json()[0]["numero_de_asistentes"] == 3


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


def test_generales(client, remotos):
    r = client.get("/api/estadisticas", headers=ADMIN)
    assert r.status_code == 200
    assert len(r.json()) == 3
    assert r.json()[0] == {"metrica": "Totales de todos los festivales", "evento_correspondiente": "Todos los festivales",
                           "volumen_de_visitas": 3, "volumen_de_ventas_e_ingresos": 599}
    assert r.json()[2]["evento_correspondiente"] == "Subsonic Japan"


def test_no_existe_estadistica_por_id(client):
    # El endpoint /estadisticas/{id_estadistica} ya no existe
    assert client.get("/api/estadisticas/total", headers=ADMIN).status_code == 404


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

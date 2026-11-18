import httpx
import pytest

from utilidades import config, errores
from utilidades.clients import eventos_client, remoto


def test_sin_url_devuelve_vacio(monkeypatch):
    monkeypatch.setattr(config, "EVENTOS_URL", "")
    assert eventos_client.festivales() == []


def test_servicio_caido(monkeypatch):
    monkeypatch.setattr(config, "EVENTOS_URL", "http://eventos")

    def falla(*args, **kwargs):
        raise httpx.ConnectError("caido")
    monkeypatch.setattr(remoto.httpx, "get", falla)
    with pytest.raises(errores.ErrorApi) as error:
        eventos_client.festivales()
    assert error.value.estado == 503


def test_reenvia_token(monkeypatch):
    monkeypatch.setattr(config, "EVENTOS_URL", "http://eventos")
    recibido = {}

    def falso(url, headers=None, params=None, timeout=None):
        recibido.update(url=url, headers=headers)
        return httpx.Response(200, json=[{"id_festival": 1}], request=httpx.Request("GET", url))
    monkeypatch.setattr(remoto.httpx, "get", falso)
    assert eventos_client.entradas("abc") == [{"id_festival": 1}]
    assert recibido == {"url": "http://eventos/entradas", "headers": {"Authorization": "Bearer abc"}}

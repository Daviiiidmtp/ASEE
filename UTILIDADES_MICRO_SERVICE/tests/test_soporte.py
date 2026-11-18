from conftest import ADMIN, USUARIOS, cabecera

ANA = cabecera("token-ana")
LUIS = cabecera("token-luis")


def nueva(cliente, cabeceras=ANA, usuario="token-ana", mensaje="No me llega la entrada", categoria="tecnico"):
    cuerpo = {"usuario": USUARIOS[usuario], "estado_consulta": "resuelta",
              "mensaje": mensaje, "categoria_contacto": categoria}
    return cliente.post("/api/soporte", json=cuerpo, headers=cabeceras)


def test_crear_consulta(client):
    r = nueva(client)
    assert r.status_code == 201
    assert r.json()["id_consulta"] == 1
    assert r.json()["estado_consulta"] == "pendiente"
    assert r.json()["usuario"]["email"] == "ana@test.com"


def test_ids_consecutivos(client):
    nueva(client)
    assert nueva(client).json()["id_consulta"] == 2


def test_crear_en_nombre_de_otro(client):
    assert nueva(client, cabeceras=LUIS, usuario="token-ana").status_code == 403


def test_crear_datos_invalidos(client):
    r = client.post("/api/soporte", json={"mensaje": "Hola", "categoria_contacto": "inventada"}, headers=ANA)
    assert r.status_code == 400


def test_cuenta_desactivada(client):
    assert client.get("/api/soporte", headers=cabecera("token-baja")).status_code == 403


def test_listar_propias_y_admin(client):
    nueva(client)
    nueva(client, cabeceras=LUIS, usuario="token-luis")
    assert len(client.get("/api/soporte", headers=ANA).json()) == 1
    assert len(client.get("/api/soporte", headers=ADMIN).json()) == 2


def test_obtener_por_id(client):
    nueva(client)
    assert client.get("/api/soporte/1", headers=ANA).status_code == 200
    assert client.get("/api/soporte/1", headers=LUIS).status_code == 403
    assert client.get("/api/soporte/1", headers=ADMIN).status_code == 200
    assert client.get("/api/soporte/99", headers=ADMIN).status_code == 404


def test_actualizar_mensaje(client):
    nueva(client)
    r = client.put("/api/soporte/1", json={"mensaje": "Ya me ha llegado", "categoria_contacto": "general"}, headers=ANA)
    assert r.status_code == 200
    assert r.json()["mensaje"] == "Ya me ha llegado"
    assert r.json()["categoria_contacto"] == "general"


def test_solo_admin_cambia_estado(client):
    nueva(client)
    assert client.put("/api/soporte/1", json={"estado_consulta": "cerrada"}, headers=ANA).status_code == 403
    r = client.put("/api/soporte/1", json={"estado_consulta": "resuelta"}, headers=ADMIN)
    assert r.status_code == 200
    assert r.json()["estado_consulta"] == "resuelta"


def test_no_editar_consulta_cerrada(client):
    nueva(client)
    client.put("/api/soporte/1", json={"estado_consulta": "cerrada"}, headers=ADMIN)
    assert client.put("/api/soporte/1", json={"mensaje": "Otra cosa"}, headers=ANA).status_code == 400


def test_actualizar_sin_cambios(client):
    nueva(client)
    assert client.put("/api/soporte/1", json={}, headers=ANA).status_code == 400


def test_actualizar_inexistente(client):
    assert client.put("/api/soporte/5", json={"mensaje": "x"}, headers=ADMIN).status_code == 404


def test_mongo_caido(client, monkeypatch):
    from pymongo.errors import ServerSelectionTimeoutError

    from utilidades.repositories import soporte_repository

    def caido(email=None):
        raise ServerSelectionTimeoutError("sin conexión")
    monkeypatch.setattr(soporte_repository, "listar", caido)
    r = client.get("/api/soporte", headers=ADMIN)
    assert r.status_code == 503

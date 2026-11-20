from conftest import ADMIN, cabecera

ANA = cabecera("token-ana")
LUIS = cabecera("token-luis")


def nueva(cliente, cabeceras=ANA, mensaje="No me llega la entrada", categoria="tecnico"):
    return cliente.post("/api/soporte", json={"mensaje": mensaje, "categoria_contacto": categoria}, headers=cabeceras)


def test_crear_consulta(client):
    r = nueva(client)
    assert r.status_code == 201
    assert r.json()["id_consulta"] == 1
    assert r.json()["estado_consulta"] == "pendiente"
    assert r.json()["usuario"]["email"] == "ana@test.com"
    assert r.json()["usuario"]["id"] == "1"
    assert "activo" not in r.json()["usuario"]


def test_ids_consecutivos(client):
    nueva(client)
    assert nueva(client).json()["id_consulta"] == 2


def test_ignora_campos_que_no_estan_en_el_contrato(client):
    # El usuario sale del token y el estado siempre empieza pendiente
    r = client.post("/api/soporte", headers=ANA, json={
        "mensaje": "Hola", "categoria_contacto": "general",
        "usuario": {"email": "luis@test.com"}, "estado_consulta": "resuelta"})
    assert r.status_code == 201
    assert r.json()["usuario"]["email"] == "ana@test.com"
    assert r.json()["estado_consulta"] == "pendiente"


def test_crear_datos_invalidos(client):
    assert nueva(client, categoria="inventada").status_code == 400
    assert client.post("/api/soporte", json={"categoria_contacto": "general"}, headers=ANA).status_code == 400


def test_crear_mensaje_vacio_o_solo_espacios(client):
    assert nueva(client, mensaje="").status_code == 400
    r = nueva(client, mensaje="   ")
    assert r.status_code == 400
    assert set(r.json()) == {"mensaje"}


def test_crear_sin_token(client):
    assert client.post("/api/soporte", json={"mensaje": "x", "categoria_contacto": "general"}).status_code == 401


def test_cuenta_desactivada(client):
    assert client.get("/api/soporte", headers=cabecera("token-baja")).status_code == 403


def test_listar_propias_y_admin(client):
    nueva(client)
    nueva(client, cabeceras=LUIS)
    assert len(client.get("/api/soporte", headers=ANA).json()) == 1
    assert len(client.get("/api/soporte", headers=ADMIN).json()) == 2


def test_obtener_por_id(client):
    nueva(client)
    assert client.get("/api/soporte/1", headers=ANA).status_code == 200
    assert client.get("/api/soporte/1", headers=LUIS).status_code == 403
    assert client.get("/api/soporte/1", headers=ADMIN).status_code == 200
    assert client.get("/api/soporte/99", headers=ADMIN).status_code == 404
    assert client.get("/api/soporte/abc", headers=ADMIN).status_code == 400


def test_admin_cambia_estado(client):
    nueva(client)
    r = client.put("/api/soporte/1", json={"estado_consulta": "resuelta"}, headers=ADMIN)
    assert r.status_code == 200
    assert r.json()["estado_consulta"] == "resuelta"
    assert r.json()["mensaje"] == "No me llega la entrada"


def test_put_solo_cambia_el_estado(client):
    nueva(client)
    r = client.put("/api/soporte/1", headers=ADMIN, json={
        "estado_consulta": "en_proceso", "mensaje": "Otro", "categoria_contacto": "pago"})
    assert r.status_code == 200
    assert r.json()["estado_consulta"] == "en_proceso"
    assert r.json()["mensaje"] == "No me llega la entrada"
    assert r.json()["categoria_contacto"] == "tecnico"


def test_solo_admin_cambia_estado(client):
    nueva(client)
    assert client.put("/api/soporte/1", json={"estado_consulta": "cerrada"}, headers=ANA).status_code == 403
    assert client.get("/api/soporte/1", headers=ANA).json()["estado_consulta"] == "pendiente"


def test_put_sin_estado_o_estado_invalido(client):
    nueva(client)
    assert client.put("/api/soporte/1", json={}, headers=ADMIN).status_code == 400
    assert client.put("/api/soporte/1", json={"estado_consulta": "inventado"}, headers=ADMIN).status_code == 400


def test_actualizar_inexistente(client):
    assert client.put("/api/soporte/5", json={"estado_consulta": "cerrada"}, headers=ADMIN).status_code == 404


def test_mongo_caido(client, monkeypatch):
    from pymongo.errors import ServerSelectionTimeoutError

    from utilidades.repositories import soporte_repository

    def caido(email=None):
        raise ServerSelectionTimeoutError("sin conexión")
    monkeypatch.setattr(soporte_repository, "listar", caido)
    r = client.get("/api/soporte", headers=ADMIN)
    assert r.status_code == 503


def test_sin_usuario_configurado_no_entra_nadie(client, monkeypatch):
    from utilidades.clients import usuario_client
    monkeypatch.setattr(usuario_client, "configurado", lambda: False)
    r = client.get("/api/soporte", headers=ADMIN)
    assert r.status_code == 503
    assert "Usuario" in r.json()["mensaje"]


def test_email_con_mayusculas_ve_sus_consultas(client, monkeypatch):
    from conftest import USUARIOS

    from utilidades.repositories import soporte_repository
    monkeypatch.setitem(USUARIOS, "token-mayus", {"id": "9", "nombre": "Ana", "apellidos": "L",
                                                  "email": "Ana.Lopez@Test.com", "rol": "cliente"})
    mayus = cabecera("token-mayus")
    r = nueva(client, cabeceras=mayus)
    assert r.json()["usuario"]["email"] == "ana.lopez@test.com"
    # Consulta antigua guardada con mayúsculas (antes del arreglo)
    soporte_repository.crear({"id": "9", "nombre": "Ana", "apellidos": "L", "email": "Ana.Lopez@Test.com",
                              "rol": "cliente"}, "pendiente", "Antigua", "general")
    assert len(client.get("/api/soporte", headers=mayus).json()) == 2
    # Un email parecido (el punto no es comodín) no ve las suyas
    monkeypatch.setitem(USUARIOS, "token-otro", {"id": "10", "nombre": "X", "apellidos": "Y",
                                                 "email": "anaxlopez@test.com", "rol": "cliente"})
    assert client.get("/api/soporte", headers=cabecera("token-otro")).json() == []

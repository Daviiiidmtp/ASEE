from conftest import cabecera, registrar


def test_sin_token(client):
    assert client.get("/api/users").status_code in (401, 403)


def test_registro_cliente_por_defecto(client):
    r = registrar(client, "ana@test.com")
    assert r.status_code == 200
    assert r.json()["usuario"]["rol"] == "cliente"


def test_registro_proveedor(client):
    r = registrar(client, "prov@test.com", rol="proveedor")
    assert r.json()["usuario"]["rol"] == "proveedor"
    assert "tipo_servicio" in r.json()["usuario"]


def test_no_se_puede_registrar_admin(client):
    assert registrar(client, "ana@test.com", rol="admin").status_code == 403


def test_admin_por_configuracion(client):
    assert registrar(client, "admin@subsonic.com").json()["usuario"]["rol"] == "admin"


def test_registro_datos_invalidos(client):
    r = client.post("/api/users", json={"nombre": "Ana"}, headers=cabecera("ana@test.com"))
    assert r.status_code == 422


def test_obtener_perfil(client):
    registrar(client, "ana@test.com")
    r = client.get("/api/users", headers=cabecera("ana@test.com"))
    assert r.status_code == 200
    assert r.json()["email"] == "ana@test.com"


def test_obtener_perfil_no_registrado(client):
    assert client.get("/api/users", headers=cabecera("nadie@test.com")).status_code == 404

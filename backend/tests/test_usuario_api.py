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


def test_actualizar_perfil_cliente(client):
    registrar(client, "ana@test.com")
    cuerpo = {"nombre": "Ana María", "apellidos": "López", "email": "ana@test.com",
              "rol": "cliente", "telefono": "600111222", "direccion": "Cáceres"}
    r = client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com"))
    assert r.status_code == 200
    assert r.json()["nombre"] == "Ana María"
    assert r.json()["telefono"] == "600111222"


def test_actualizar_perfil_proveedor(client):
    registrar(client, "prov@test.com", rol="proveedor")
    cuerpo = {"nombre": "Pepe", "apellidos": "Ruiz", "email": "prov@test.com",
              "rol": "proveedor", "tipo_servicio": "Comida", "descripcion_servicio": "Hamburguesas"}
    r = client.put("/api/users", json=cuerpo, headers=cabecera("prov@test.com"))
    assert r.status_code == 200
    assert r.json()["tipo_servicio"] == "Comida"


def test_actualizar_perfil_rol_distinto(client):
    registrar(client, "ana@test.com")
    cuerpo = {"nombre": "Ana", "apellidos": "López", "email": "ana@test.com", "rol": "admin"}
    assert client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com")).status_code == 400


def test_actualizar_perfil_otro_email(client):
    registrar(client, "ana@test.com")
    cuerpo = {"nombre": "Ana", "apellidos": "López", "email": "otro@test.com", "rol": "cliente"}
    assert client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com")).status_code == 400


def test_actualizar_perfil_incompleto(client):
    registrar(client, "ana@test.com")
    r = client.put("/api/users", json={"nombre": "Ana"}, headers=cabecera("ana@test.com"))
    assert r.status_code == 422


def test_desactivar_cuenta(client):
    registrar(client, "ana@test.com")
    r = client.post("/api/users/disable", headers=cabecera("ana@test.com"))
    assert r.status_code == 200
    assert client.get("/api/users", headers=cabecera("ana@test.com")).status_code == 403


def test_eliminar_cuenta(client):
    registrar(client, "ana@test.com")
    assert client.delete("/api/users", headers=cabecera("ana@test.com")).status_code == 200
    assert client.get("/api/users", headers=cabecera("ana@test.com")).status_code == 404


def test_eliminar_cuenta_inexistente(client):
    assert client.delete("/api/users", headers=cabecera("nadie@test.com")).status_code == 404

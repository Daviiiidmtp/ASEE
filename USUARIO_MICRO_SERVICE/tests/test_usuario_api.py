from conftest import cabecera, registrar


def test_sin_token(client):
    assert client.get("/api/users").status_code == 401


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
    r = client.post("/api/users", json={"nombre": "Ana", "rol": "jefe"}, headers=cabecera("ana@test.com"))
    assert r.status_code == 422


def test_registro_sin_cuerpo(client):
    assert client.post("/api/users", headers=cabecera("ana@test.com")).status_code == 422


def test_registro_campos_opcionales(client):
    r = client.post("/api/users", json={}, headers=cabecera("ana@test.com"))
    assert r.status_code == 200
    usuario = r.json()["usuario"]
    assert usuario["email"] == "ana@test.com"
    assert usuario["nombre"] == "ana"
    assert usuario["apellidos"] == ""


def test_token_ausente_devuelve_401(client):
    for metodo, ruta in [("get", "/api/users"), ("post", "/api/users"), ("put", "/api/users"),
                         ("delete", "/api/users"), ("post", "/api/users/disable")]:
        assert getattr(client, metodo)(ruta).status_code == 401, (metodo, ruta)


def test_obtener_perfil(client):
    registrar(client, "ana@test.com")
    r = client.get("/api/users", headers=cabecera("ana@test.com"))
    assert r.status_code == 200
    assert r.json()["email"] == "ana@test.com"


def test_obtener_perfil_no_registrado(client):
    assert client.get("/api/users", headers=cabecera("nadie@test.com")).status_code == 404


def test_actualizar_perfil_cliente(client):
    id_usuario = registrar(client, "ana@test.com").json()["usuario"]["id"]
    cuerpo = {"id": id_usuario, "nombre": "Ana María", "apellidos": "López", "email": "ana@test.com",
              "rol": "cliente", "telefono": "600111222", "direccion": "Cáceres"}
    r = client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com"))
    assert r.status_code == 200
    assert r.json()["nombre"] == "Ana María"
    assert r.json()["telefono"] == "600111222"


def test_actualizar_perfil_proveedor(client):
    id_usuario = registrar(client, "prov@test.com", rol="proveedor").json()["usuario"]["id"]
    cuerpo = {"id": id_usuario, "nombre": "Pepe", "apellidos": "Ruiz", "email": "prov@test.com",
              "rol": "proveedor", "tipo_servicio": "Comida", "descripcion_servicio": "Hamburguesas"}
    r = client.put("/api/users", json=cuerpo, headers=cabecera("prov@test.com"))
    assert r.status_code == 200
    assert r.json()["tipo_servicio"] == "Comida"


def test_actualizar_perfil_rol_distinto(client):
    id_usuario = registrar(client, "ana@test.com").json()["usuario"]["id"]
    cuerpo = {"id": id_usuario, "nombre": "Ana", "apellidos": "López", "email": "ana@test.com", "rol": "admin"}
    assert client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com")).status_code == 400


def test_actualizar_perfil_otro_email(client):
    id_usuario = registrar(client, "ana@test.com").json()["usuario"]["id"]
    cuerpo = {"id": id_usuario, "nombre": "Ana", "apellidos": "López", "email": "otro@test.com", "rol": "cliente"}
    assert client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com")).status_code == 400


def test_actualizar_perfil_otro_id(client):
    registrar(client, "ana@test.com")
    cuerpo = {"id": "999", "nombre": "Ana", "apellidos": "López", "email": "ana@test.com", "rol": "cliente"}
    assert client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com")).status_code == 400


def test_actualizar_perfil_con_su_id(client):
    id_usuario = registrar(client, "ana@test.com").json()["usuario"]["id"]
    cuerpo = {"id": id_usuario, "nombre": "Ana", "apellidos": "Gil", "email": "ana@test.com", "rol": "cliente"}
    r = client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com"))
    assert r.status_code == 200
    assert r.json()["apellidos"] == "Gil"


def test_actualizar_perfil_sin_id(client):
    registrar(client, "ana@test.com")
    cuerpo = {"nombre": "Ana", "apellidos": "López", "email": "ana@test.com", "rol": "cliente"}
    assert client.put("/api/users", json=cuerpo, headers=cabecera("ana@test.com")).status_code == 422


def test_actualizar_perfil_sin_cuerpo(client):
    registrar(client, "ana@test.com")
    assert client.put("/api/users", headers=cabecera("ana@test.com")).status_code == 422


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

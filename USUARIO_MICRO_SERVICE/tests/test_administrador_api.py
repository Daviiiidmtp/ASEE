from conftest import cabecera, registrar

from usuario.clients import espacios_client

ADMIN = cabecera("admin@subsonic.com")


def test_admin_requiere_token(client):
    for metodo, ruta in [("get", "/api/users/all"), ("get", "/api/users/proveedores"),
                         ("put", "/api/users/ana@test.com/rol")]:
        assert getattr(client, metodo)(ruta).status_code == 401, (metodo, ruta)


def test_cambiar_rol_sin_cuerpo(client):
    registrar(client, "admin@subsonic.com")
    registrar(client, "ana@test.com")
    assert client.put("/api/users/ana@test.com/rol", headers=ADMIN).status_code == 422


def test_cambiar_rol_email_invalido(client):
    registrar(client, "admin@subsonic.com")
    r = client.put("/api/users/no-es-un-email/rol", json={"rol": "cliente"}, headers=ADMIN)
    assert r.status_code == 422


def test_listar_usuarios(client):
    registrar(client, "admin@subsonic.com")
    registrar(client, "ana@test.com")
    r = client.get("/api/users/all", headers=ADMIN)
    assert r.status_code == 200
    assert len(r.json()) == 2


def test_listar_usuarios_sin_ser_admin(client):
    registrar(client, "ana@test.com")
    assert client.get("/api/users/all", headers=cabecera("ana@test.com")).status_code == 403


def test_cambiar_rol(client):
    registrar(client, "admin@subsonic.com")
    registrar(client, "ana@test.com")
    r = client.put("/api/users/ana@test.com/rol", json={"rol": "proveedor"}, headers=ADMIN)
    assert r.status_code == 200
    assert r.json()["usuario"]["rol"] == "proveedor"


def test_cambiar_rol_invalido(client):
    registrar(client, "admin@subsonic.com")
    registrar(client, "ana@test.com")
    r = client.put("/api/users/ana@test.com/rol", json={"rol": "jefe"}, headers=ADMIN)
    assert r.status_code == 422


def test_cambiar_rol_usuario_inexistente(client):
    registrar(client, "admin@subsonic.com")
    r = client.put("/api/users/nadie@test.com/rol", json={"rol": "cliente"}, headers=ADMIN)
    assert r.status_code == 404


def test_cambiar_rol_sin_ser_admin(client):
    registrar(client, "ana@test.com")
    r = client.put("/api/users/ana@test.com/rol", json={"rol": "admin"}, headers=cabecera("ana@test.com"))
    assert r.status_code == 403


def test_proveedores_sin_espacios(client):
    registrar(client, "admin@subsonic.com")
    registrar(client, "prov@test.com", rol="proveedor", nombre="Pepe", apellidos="Ruiz")
    r = client.get("/api/users/proveedores", headers=ADMIN)
    assert r.status_code == 200
    assert r.json() == [{
        "id": r.json()[0]["id"], "nombre": "Pepe Ruiz", "email": "prov@test.com",
        "espacio": "Sin espacio", "alquileres_activos": 0, "estado": "activo",
    }]


def test_proveedores_con_alquileres(client, monkeypatch):
    pedidos = []

    async def falso(id_proveedor, token):
        pedidos.append(id_proveedor)
        return [{"estado": "confirmado", "negocio": "Burger Stand"}, {"estado": "cancelado"}]

    monkeypatch.setattr(espacios_client, "alquileres_de_proveedor", falso)
    registrar(client, "admin@subsonic.com")
    registrar(client, "prov@test.com", rol="proveedor")
    proveedor = client.get("/api/users/proveedores", headers=ADMIN).json()[0]
    assert proveedor["alquileres_activos"] == 1
    assert proveedor["espacio"] == "Burger Stand"
    # A Espacios se le pide por el id de Usuario, no por el correo
    assert pedidos == [proveedor["id"]]

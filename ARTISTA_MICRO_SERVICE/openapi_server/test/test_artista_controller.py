"""Endpoints de /artistas probados con Connexion contra la especificación."""
import unittest
from unittest import mock

import requests

from openapi_server.test import ADMIN, ApiTestCase, FakeResponse

ARTISTA = {
    "nombre": "Tiësto",
    "imgUrl": "https://img/tiesto.jpg",
    "redes_sociales": ["https://x.com/tiesto"],
    "genero_musical": ["trance", "house"],
}


class ObtenerArtistasTests(ApiTestCase):
    def test_lista_vacia(self):
        r = self.client.get("/api/artistas")
        self.assertEqual(r.status_code, 200)
        self.assertEqual(r.json(), [])

    def test_lista_con_artistas(self):
        self.crear_artista("A")
        self.crear_artista("B")
        r = self.client.get("/api/artistas")
        self.assertEqual(r.status_code, 200)
        self.assertEqual([a["nombre"] for a in r.json()], ["A", "B"])


class ObtenerArtistaPorIdTests(ApiTestCase):
    def test_devuelve_el_esquema_artista(self):
        id_artista = self.crear_artista(**{k: v for k, v in ARTISTA.items() if k != "nombre"})
        r = self.client.get(f"/api/artistas/{id_artista}")
        self.assertEqual(r.status_code, 200)
        self.assertEqual(r.json(), {"id_artista": id_artista, **ARTISTA})

    def test_no_existe_404(self):
        self.assertMensaje(self.client.get("/api/artistas/999"), 404)

    def test_id_no_numerico_404(self):
        self.assertMensaje(self.client.get("/api/artistas/abc"), 404)


class RegistrarArtistaTests(ApiTestCase):
    def test_admin_registra_201(self):
        r = self.client.post("/api/artistas", json=ARTISTA, headers=ADMIN)
        self.assertEqual(r.status_code, 201)
        cuerpo = r.json()  # ArtistaRegistradoResponse
        self.assertEqual(set(cuerpo), {"mensaje", "id_artista"})
        self.assertGreaterEqual(cuerpo["id_artista"], 1)

    def test_solo_nombre_obligatorio(self):
        r = self.client.post("/api/artistas", json={"nombre": "Solo"}, headers=ADMIN)
        self.assertEqual(r.status_code, 201)
        artista = self.client.get(f"/api/artistas/{r.json()['id_artista']}").json()
        self.assertEqual(artista["redes_sociales"], [])
        self.assertIsNone(artista["imgUrl"])

    def test_sin_token_401(self):
        self.assertMensaje(self.client.post("/api/artistas", json=ARTISTA), 401)

    def test_cabecera_sin_bearer_401(self):
        r = self.client.post("/api/artistas", json=ARTISTA, headers={"Authorization": "Basic abc"})
        self.assertMensaje(r, 401)

    def test_no_admin_403(self):
        r = self.client.post("/api/artistas", json=ARTISTA, headers={"Authorization": "Bearer otro"})
        self.assertMensaje(r, 403)

    def test_sin_nombre_400(self):
        self.assertMensaje(self.client.post("/api/artistas", json={"imgUrl": None}, headers=ADMIN), 400)

    def test_nombre_vacio_400(self):
        self.assertMensaje(self.client.post("/api/artistas", json={"nombre": ""}, headers=ADMIN), 400)

    def test_nombre_solo_espacios_400(self):
        self.assertMensaje(self.client.post("/api/artistas", json={"nombre": "   "}, headers=ADMIN), 400)

    def test_redes_no_es_lista_400(self):
        r = self.client.post("/api/artistas", json={"nombre": "A", "redes_sociales": "x"}, headers=ADMIN)
        self.assertMensaje(r, 400)

    def test_cuerpo_no_json_400(self):
        r = self.client.post("/api/artistas", content="hola",
                             headers={**ADMIN, "Content-Type": "text/plain"})
        self.assertMensaje(r, 400)


class ValidacionConUsuarioTests(ApiTestCase):
    """Comunicación síncrona Artista -> Usuario (GET /users) para validar el admin."""

    def setUp(self):
        super().setUp()
        self.env = mock.patch.dict("os.environ", {"USUARIO_URL": "http://usuario/api"})
        self.env.start()
        self.addCleanup(self.env.stop)
        self.token = {"Authorization": "Bearer token-firebase"}

    def test_admin_en_usuario_201(self):
        with mock.patch("requests.get", return_value=FakeResponse(200, {"rol": "admin"})) as get:
            r = self.client.post("/api/artistas", json=ARTISTA, headers=self.token)
        self.assertEqual(r.status_code, 201)
        self.assertEqual(get.call_args.args[0], "http://usuario/api/users")
        self.assertEqual(get.call_args.kwargs["headers"], {"Authorization": "Bearer token-firebase"})

    def test_cliente_403(self):
        with mock.patch("requests.get", return_value=FakeResponse(200, {"rol": "cliente"})):
            self.assertMensaje(self.client.post("/api/artistas", json=ARTISTA, headers=self.token), 403)

    def test_token_rechazado_401(self):
        with mock.patch("requests.get", return_value=FakeResponse(401)):
            self.assertMensaje(self.client.post("/api/artistas", json=ARTISTA, headers=self.token), 401)

    def test_cuenta_desactivada_403(self):
        with mock.patch("requests.get", return_value=FakeResponse(403)):
            self.assertMensaje(self.client.post("/api/artistas", json=ARTISTA, headers=self.token), 403)

    def test_usuario_caido_500(self):
        with mock.patch("requests.get", side_effect=requests.ConnectionError):
            self.assertMensaje(self.client.post("/api/artistas", json=ARTISTA, headers=self.token), 500)


class ActualizarArtistaTests(ApiTestCase):
    def test_actualiza_200(self):
        id_artista = self.crear_artista()
        r = self.client.put(f"/api/artistas/{id_artista}", json={**ARTISTA, "nombre": "Nuevo"}, headers=ADMIN)
        self.assertMensaje(r, 200)
        self.assertEqual(self.client.get(f"/api/artistas/{id_artista}").json()["nombre"], "Nuevo")

    def test_no_existe_404(self):
        self.assertMensaje(self.client.put("/api/artistas/999", json=ARTISTA, headers=ADMIN), 404)

    def test_datos_invalidos_400(self):
        id_artista = self.crear_artista()
        self.assertMensaje(self.client.put(f"/api/artistas/{id_artista}", json={"nombre": ""}, headers=ADMIN), 400)

    def test_sin_token_401(self):
        id_artista = self.crear_artista()
        self.assertMensaje(self.client.put(f"/api/artistas/{id_artista}", json=ARTISTA), 401)

    def test_no_admin_403(self):
        id_artista = self.crear_artista()
        r = self.client.put(f"/api/artistas/{id_artista}", json=ARTISTA, headers={"Authorization": "Bearer otro"})
        self.assertMensaje(r, 403)


class EliminarArtistaTests(ApiTestCase):
    def test_elimina_200_y_borra_canciones_y_horarios(self):
        id_artista = self.crear_artista()
        self.crear_cancion(id_artista)
        self.crear_horario(id_artista)
        self.assertMensaje(self.client.delete(f"/api/artistas/{id_artista}", headers=ADMIN), 200)
        self.assertMensaje(self.client.get(f"/api/artistas/{id_artista}"), 404)
        self.assertEqual(self.client.get("/api/canciones").json(), [])
        self.assertEqual(self.client.get("/api/horarios").json(), [])

    def test_no_existe_404(self):
        self.assertMensaje(self.client.delete("/api/artistas/999", headers=ADMIN), 404)

    def test_sin_token_401(self):
        self.assertMensaje(self.client.delete("/api/artistas/1"), 401)

    def test_no_admin_403(self):
        id_artista = self.crear_artista()
        r = self.client.delete(f"/api/artistas/{id_artista}", headers={"Authorization": "Bearer otro"})
        self.assertMensaje(r, 403)


class CorsTests(ApiTestCase):
    """El frontend (http://localhost:5173 por defecto) puede llamar a la API desde el navegador."""

    def test_origen_permitido(self):
        r = self.client.get("/api/artistas", headers={"Origin": "http://localhost:5173"})
        self.assertEqual(r.headers.get("access-control-allow-origin"), "http://localhost:5173")

    def test_preflight_de_escritura(self):
        r = self.client.options("/api/artistas", headers={
            "Origin": "http://localhost:5173",
            "Access-Control-Request-Method": "POST",
            "Access-Control-Request-Headers": "authorization,content-type",
        })
        self.assertEqual(r.status_code, 200)
        self.assertEqual(r.headers.get("access-control-allow-origin"), "http://localhost:5173")

    def test_origen_no_permitido(self):
        r = self.client.get("/api/artistas", headers={"Origin": "http://otro-sitio.com"})
        self.assertIsNone(r.headers.get("access-control-allow-origin"))


if __name__ == "__main__":
    unittest.main()

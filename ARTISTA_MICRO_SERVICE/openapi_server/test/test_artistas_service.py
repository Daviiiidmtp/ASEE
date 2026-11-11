import unittest
from unittest import mock

import requests

from openapi_server.test import ADMIN, BaseTestCase


class FakeResponse:
    def __init__(self, status, payload=None):
        self.status_code = status
        self._payload = payload or {}

    def json(self):
        return self._payload


class AuthTests(BaseTestCase):
    def test_sin_token_401(self):
        self.assertEqual(self.client.post("/api/artistas", json={"nombre": "X"}).status_code, 401)

    def test_token_distinto_del_admin_403(self):
        r = self.client.post("/api/artistas", json={"nombre": "X"},
                             headers={"Authorization": "Bearer otro"})
        self.assertEqual(r.status_code, 403)

    def test_lecturas_publicas(self):
        self.assertEqual(self.client.get("/api/artistas").status_code, 200)
        self.assertEqual(self.client.get("/api/canciones").status_code, 200)
        self.assertEqual(self.client.get("/api/horarios").status_code, 200)

    def test_usuario_admin_permitido(self):
        with mock.patch.dict("os.environ", {"USUARIO_URL": "http://usuario/api"}), \
             mock.patch("requests.get", return_value=FakeResponse(200, {"rol": "admin"})) as get:
            r = self.client.post("/api/artistas", json={"nombre": "X"},
                                 headers={"Authorization": "Bearer jwt"})
        self.assertEqual(r.status_code, 201)
        self.assertEqual(get.call_args.args[0], "http://usuario/api/users")

    def test_usuario_no_admin_403(self):
        with mock.patch.dict("os.environ", {"USUARIO_URL": "http://usuario/api"}), \
             mock.patch("requests.get", return_value=FakeResponse(200, {"rol": "cliente"})):
            r = self.client.post("/api/artistas", json={"nombre": "X"},
                                 headers={"Authorization": "Bearer jwt"})
        self.assertEqual(r.status_code, 403)

    def test_usuario_token_invalido_401(self):
        with mock.patch.dict("os.environ", {"USUARIO_URL": "http://usuario/api"}), \
             mock.patch("requests.get", return_value=FakeResponse(401)):
            r = self.client.post("/api/artistas", json={"nombre": "X"},
                                 headers={"Authorization": "Bearer jwt"})
        self.assertEqual(r.status_code, 401)

    def test_usuario_caido_500(self):
        with mock.patch.dict("os.environ", {"USUARIO_URL": "http://usuario/api"}), \
             mock.patch("requests.get", side_effect=requests.ConnectionError):
            r = self.client.post("/api/artistas", json={"nombre": "X"},
                                 headers={"Authorization": "Bearer jwt"})
        self.assertEqual(r.status_code, 500)


class ArtistaTests(BaseTestCase):
    def test_crud_completo(self):
        id_artista = self.create_artist(imgUrl="http://img", redes_sociales=["ig"], genero_musical=["house"])
        r = self.client.get(f"/api/artistas/{id_artista}")
        self.assertEqual(r.get_json()["genero_musical"], ["house"])
        r = self.client.put(f"/api/artistas/{id_artista}", headers=ADMIN, json={"nombre": "Nuevo"})
        self.assertEqual(r.status_code, 200)
        self.assertEqual(self.client.get(f"/api/artistas/{id_artista}").get_json()["nombre"], "Nuevo")
        self.assertEqual(self.client.delete(f"/api/artistas/{id_artista}", headers=ADMIN).status_code, 200)
        self.assertEqual(self.client.get(f"/api/artistas/{id_artista}").status_code, 404)

    def test_validaciones_400(self):
        for body in ({}, {"nombre": "  "}, {"nombre": "A", "redes_sociales": "x"},
                     {"nombre": "A", "genero_musical": [1]}, {"nombre": "A", "imgUrl": 3}):
            r = self.client.post("/api/artistas", json=body, headers=ADMIN)
            self.assertEqual(r.status_code, 400, body)

    def test_put_valida_igual_que_post(self):
        id_artista = self.create_artist()
        r = self.client.put(f"/api/artistas/{id_artista}", headers=ADMIN,
                            json={"nombre": "A", "redes_sociales": "x"})
        self.assertEqual(r.status_code, 400)

    def test_404(self):
        self.assertEqual(self.client.put("/api/artistas/99", headers=ADMIN, json={"nombre": "A"}).status_code, 404)
        self.assertEqual(self.client.delete("/api/artistas/99", headers=ADMIN).status_code, 404)

    def test_persistencia_entre_conexiones(self):
        id_artista = self.create_artist("Persistente")
        from openapi_server import database
        database.crear_tablas()  # un "reinicio" no borra datos
        self.assertEqual(self.client.get(f"/api/artistas/{id_artista}").get_json()["nombre"], "Persistente")


class CancionTests(BaseTestCase):
    def test_crud_y_listado_por_artista(self):
        a = self.create_artist()
        r = self.client.post("/api/canciones", headers=ADMIN, json={"titulo": "Red Lights", "id_artista": a})
        self.assertEqual(r.status_code, 201)
        id_cancion = r.get_json()["id_cancion"]
        self.assertEqual(len(self.client.get(f"/api/artistas/{a}/canciones").get_json()), 1)
        r = self.client.put(f"/api/canciones/{id_cancion}", headers=ADMIN,
                            json={"titulo": "Otra", "id_artista": a, "videoId": "abc"})
        self.assertEqual(r.get_json()["videoId"], "abc")
        self.assertEqual(self.client.delete(f"/api/canciones/{id_cancion}", headers=ADMIN).status_code, 200)
        self.assertEqual(self.client.get(f"/api/canciones/{id_cancion}").status_code, 404)

    def test_artista_inexistente_404(self):
        r = self.client.post("/api/canciones", headers=ADMIN, json={"titulo": "X", "id_artista": 99})
        self.assertEqual(r.status_code, 404)
        self.assertEqual(self.client.get("/api/artistas/99/canciones").status_code, 404)

    def test_validacion_400(self):
        a = self.create_artist()
        for body in ({"id_artista": a}, {"titulo": " ", "id_artista": a},
                     {"titulo": "X", "id_artista": "1"}, {"titulo": "X", "id_artista": True}):
            self.assertEqual(self.client.post("/api/canciones", headers=ADMIN, json=body).status_code, 400, body)

    def test_put_cancion_inexistente_404(self):
        a = self.create_artist()
        r = self.client.put("/api/canciones/99", headers=ADMIN, json={"titulo": "X", "id_artista": a})
        self.assertEqual(r.status_code, 404)


class HorarioTests(BaseTestCase):
    def body(self, artista, **extra):
        return {"id_festival": 1, "id_espacio": 1, "id_artista": artista,
                "stage": "Main Stage", "hora": "22:00", **extra}

    def test_crud_y_filtros(self):
        a, b = self.create_artist("A"), self.create_artist("B")
        h = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a))
        self.assertEqual(h.status_code, 201)
        self.client.post("/api/horarios", headers=ADMIN, json=self.body(b, id_festival=2))
        self.assertEqual(len(self.client.get("/api/horarios").get_json()), 2)
        self.assertEqual(len(self.client.get("/api/horarios?id_festival=2").get_json()), 1)
        self.assertEqual(len(self.client.get(f"/api/horarios?id_artista={a}").get_json()), 1)
        id_h = h.get_json()["id_horario"]
        r = self.client.put(f"/api/horarios/{id_h}", headers=ADMIN, json=self.body(a, hora="23:00"))
        self.assertEqual(r.get_json()["hora"], "23:00")
        self.assertEqual(self.client.delete(f"/api/horarios/{id_h}", headers=ADMIN).status_code, 200)

    def test_conflicto_400(self):
        a = self.create_artist()
        self.client.post("/api/horarios", headers=ADMIN, json=self.body(a))
        r = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a, hora="01:00"))
        self.assertEqual(r.status_code, 400)

    def test_update_a_combinacion_existente_400(self):
        a = self.create_artist()
        self.client.post("/api/horarios", headers=ADMIN, json=self.body(a))
        h2 = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a, id_espacio=2)).get_json()
        r = self.client.put(f"/api/horarios/{h2['id_horario']}", headers=ADMIN, json=self.body(a))
        self.assertEqual(r.status_code, 400)

    def test_artista_inexistente_404_y_formato_400(self):
        self.assertEqual(self.client.post("/api/horarios", headers=ADMIN, json=self.body(99)).status_code, 404)
        a = self.create_artist()
        self.assertEqual(self.client.post("/api/horarios", headers=ADMIN,
                                          json=self.body(a, id_festival="x")).status_code, 400)
        self.assertEqual(self.client.post("/api/horarios", headers=ADMIN,
                                          json=self.body(a, stage=" ")).status_code, 400)

    def test_put_inexistente_404(self):
        a = self.create_artist()
        self.assertEqual(self.client.put("/api/horarios/99", headers=ADMIN, json=self.body(a)).status_code, 404)

    def test_borrar_artista_borra_canciones_y_horarios(self):
        a = self.create_artist()
        self.client.post("/api/canciones", headers=ADMIN, json={"titulo": "X", "id_artista": a})
        self.client.post("/api/horarios", headers=ADMIN, json=self.body(a))
        self.client.delete(f"/api/artistas/{a}", headers=ADMIN)
        self.assertEqual(self.client.get("/api/canciones").get_json(), [])
        self.assertEqual(self.client.get("/api/horarios").get_json(), [])

    def test_id_espacio_es_entero(self):
        a = self.create_artist()
        h = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a))
        self.assertEqual(h.status_code, 201)
        self.assertEqual(h.get_json()["id_espacio"], 1)
        for malo in ("espacio-1", 0, -3, 1.5, True):
            r = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a, id_espacio=malo))
            self.assertEqual(r.status_code, 400, malo)

    def test_validaciones_de_la_especificacion(self):
        a = self.create_artist()
        for cambio in ({"hora": "22:00 – 00:00"}, {"hora": "25:00"}, {"stage": ""},
                       {"id_festival": 0}, {"id_artista": 0}):
            r = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a, **cambio))
            self.assertEqual(r.status_code, 400, cambio)
        r = self.client.post("/api/artistas", headers=ADMIN, json={"nombre": ""})
        self.assertEqual(r.status_code, 400)

    def test_festival_o_espacio_inexistente_404(self):
        a = self.create_artist()
        env = {"EVENTOS_URL": "http://eventos/api", "ESPACIOS_URL": "http://espacios/api"}
        with mock.patch.dict("os.environ", env), \
             mock.patch("requests.get", return_value=FakeResponse(404)):
            r = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a))
        self.assertEqual(r.status_code, 404)
        with mock.patch.dict("os.environ", env), \
             mock.patch("requests.get", return_value=FakeResponse(200)):
            r = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a))
        self.assertEqual(r.status_code, 201)

    def test_eventos_caido_500(self):
        a = self.create_artist()
        with mock.patch.dict("os.environ", {"EVENTOS_URL": "http://eventos/api"}), \
             mock.patch("requests.get", side_effect=requests.ConnectionError):
            r = self.client.post("/api/horarios", headers=ADMIN, json=self.body(a))
        self.assertEqual(r.status_code, 500)


if __name__ == "__main__":
    unittest.main()

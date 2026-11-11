"""Endpoints de /horarios probados con Connexion contra la especificación."""
import unittest
from unittest import mock

import requests

from openapi_server.test import ADMIN, ApiTestCase, FakeResponse


class HorarioTests(ApiTestCase):
    def setUp(self):
        super().setUp()
        self.id_artista = self.crear_artista()

    def datos(self, **cambios):
        return {"id_festival": 1, "id_espacio": "espacio-001", "id_artista": self.id_artista,
                "stage": "Main Stage", "hora": "19:30", **cambios}

    # ---- GET /horarios
    def test_lista_vacia(self):
        r = self.client.get("/api/horarios")
        self.assertEqual(r.status_code, 200)
        self.assertEqual(r.json(), [])

    def test_filtros_por_festival_y_artista(self):
        otro = self.crear_artista("Otro")
        self.crear_horario(self.id_artista, id_festival=1)
        self.crear_horario(self.id_artista, id_festival=2)
        self.crear_horario(otro, id_festival=1)
        self.assertEqual(len(self.client.get("/api/horarios?id_festival=1").json()), 2)
        self.assertEqual(len(self.client.get(f"/api/horarios?id_artista={otro}").json()), 1)
        self.assertEqual(len(self.client.get(f"/api/horarios?id_festival=2&id_artista={self.id_artista}").json()), 1)

    def test_filtro_no_numerico_400(self):
        self.assertMensaje(self.client.get("/api/horarios?id_festival=abc"), 400)

    # ---- GET /horarios/{id}
    def test_obtener_devuelve_el_esquema_horario(self):
        id_horario = self.crear_horario(self.id_artista)
        r = self.client.get(f"/api/horarios/{id_horario}")
        self.assertEqual(r.status_code, 200)
        self.assertEqual(r.json(), {"id_horario": id_horario, **self.datos()})

    def test_obtener_no_existe_404(self):
        self.assertMensaje(self.client.get("/api/horarios/999"), 404)

    # ---- POST /horarios
    def test_registrar_201(self):
        r = self.client.post("/api/horarios", json=self.datos(), headers=ADMIN)
        self.assertEqual(r.status_code, 201)
        self.assertEqual(r.json()["id_espacio"], "espacio-001")

    def test_registrar_duplicado_400(self):
        self.crear_horario(self.id_artista)
        self.assertMensaje(self.client.post("/api/horarios", json=self.datos(hora="22:00"), headers=ADMIN), 400)

    def test_registrar_hora_con_formato_malo_400(self):
        self.assertMensaje(self.client.post("/api/horarios", json=self.datos(hora="25:99"), headers=ADMIN), 400)

    def test_registrar_stage_vacio_400(self):
        self.assertMensaje(self.client.post("/api/horarios", json=self.datos(stage=""), headers=ADMIN), 400)

    def test_registrar_id_festival_cero_400(self):
        self.assertMensaje(self.client.post("/api/horarios", json=self.datos(id_festival=0), headers=ADMIN), 400)

    def test_registrar_falta_campo_400(self):
        datos = self.datos()
        del datos["id_espacio"]
        self.assertMensaje(self.client.post("/api/horarios", json=datos, headers=ADMIN), 400)

    def test_registrar_artista_inexistente_404(self):
        self.assertMensaje(self.client.post("/api/horarios", json=self.datos(id_artista=999), headers=ADMIN), 404)

    def test_registrar_sin_token_401(self):
        self.assertMensaje(self.client.post("/api/horarios", json=self.datos()), 401)

    def test_registrar_no_admin_403(self):
        r = self.client.post("/api/horarios", json=self.datos(), headers={"Authorization": "Bearer otro"})
        self.assertMensaje(r, 403)

    # ---- comunicación síncrona Artista -> Eventos / Espacios
    def test_festival_inexistente_en_eventos_404(self):
        with mock.patch.dict("os.environ", {"EVENTOS_URL": "http://eventos/api"}), \
             mock.patch("requests.get", return_value=FakeResponse(404)) as get:
            r = self.client.post("/api/horarios", json=self.datos(), headers=ADMIN)
        self.assertMensaje(r, 404)
        self.assertEqual(get.call_args.args[0], "http://eventos/api/festivales/1")

    def test_espacio_inexistente_en_espacios_404(self):
        with mock.patch.dict("os.environ", {"ESPACIOS_URL": "http://espacios/api"}), \
             mock.patch("requests.get", return_value=FakeResponse(404)) as get:
            r = self.client.post("/api/horarios", json=self.datos(), headers=ADMIN)
        self.assertMensaje(r, 404)
        self.assertEqual(get.call_args.args[0], "http://espacios/api/espacios/espacio-001")

    def test_festival_y_espacio_existen_201(self):
        env = {"EVENTOS_URL": "http://eventos/api", "ESPACIOS_URL": "http://espacios/api"}
        with mock.patch.dict("os.environ", env), mock.patch("requests.get", return_value=FakeResponse(200)):
            r = self.client.post("/api/horarios", json=self.datos(), headers=ADMIN)
        self.assertEqual(r.status_code, 201)

    def test_eventos_caido_500(self):
        with mock.patch.dict("os.environ", {"EVENTOS_URL": "http://eventos/api"}), \
             mock.patch("requests.get", side_effect=requests.ConnectionError):
            self.assertMensaje(self.client.post("/api/horarios", json=self.datos(), headers=ADMIN), 500)

    # ---- PUT /horarios/{id}
    def test_actualizar_200(self):
        id_horario = self.crear_horario(self.id_artista)
        r = self.client.put(f"/api/horarios/{id_horario}", json=self.datos(hora="23:45"), headers=ADMIN)
        self.assertEqual(r.status_code, 200)
        self.assertEqual(r.json()["hora"], "23:45")

    def test_actualizar_no_existe_404(self):
        self.assertMensaje(self.client.put("/api/horarios/999", json=self.datos(), headers=ADMIN), 404)

    def test_actualizar_duplicado_400(self):
        self.crear_horario(self.id_artista, id_festival=1)
        id_horario = self.crear_horario(self.id_artista, id_festival=2)
        self.assertMensaje(self.client.put(f"/api/horarios/{id_horario}", json=self.datos(id_festival=1),
                                           headers=ADMIN), 400)

    def test_actualizar_sin_token_401(self):
        id_horario = self.crear_horario(self.id_artista)
        self.assertMensaje(self.client.put(f"/api/horarios/{id_horario}", json=self.datos()), 401)

    # ---- DELETE /horarios/{id}
    def test_eliminar_200(self):
        id_horario = self.crear_horario(self.id_artista)
        self.assertMensaje(self.client.delete(f"/api/horarios/{id_horario}", headers=ADMIN), 200)
        self.assertMensaje(self.client.get(f"/api/horarios/{id_horario}"), 404)

    def test_eliminar_no_existe_404(self):
        self.assertMensaje(self.client.delete("/api/horarios/999", headers=ADMIN), 404)

    def test_eliminar_sin_token_401(self):
        self.assertMensaje(self.client.delete("/api/horarios/1"), 401)

    def test_eliminar_no_admin_403(self):
        id_horario = self.crear_horario(self.id_artista)
        r = self.client.delete(f"/api/horarios/{id_horario}", headers={"Authorization": "Bearer otro"})
        self.assertMensaje(r, 403)


if __name__ == "__main__":
    unittest.main()

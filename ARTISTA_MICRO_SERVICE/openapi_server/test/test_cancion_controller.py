"""Endpoints de /canciones probados con Connexion contra la especificación."""
import unittest

from openapi_server.test import ADMIN, ApiTestCase


class CancionTests(ApiTestCase):
    def setUp(self):
        super().setUp()
        self.id_artista = self.crear_artista()

    # ---- GET /canciones y /canciones/{id}
    def test_lista_vacia(self):
        r = self.client.get("/api/canciones")
        self.assertEqual(r.status_code, 200)
        self.assertEqual(r.json(), [])

    def test_obtener_devuelve_el_esquema_cancion(self):
        id_cancion = self.crear_cancion(self.id_artista, videoId="abc123", url=None)
        r = self.client.get(f"/api/canciones/{id_cancion}")
        self.assertEqual(r.status_code, 200)
        self.assertEqual(r.json(), {"id_cancion": id_cancion, "titulo": "Adagio for Strings",
                                    "videoId": "abc123", "url": None, "id_artista": self.id_artista})

    def test_obtener_no_existe_404(self):
        self.assertMensaje(self.client.get("/api/canciones/999"), 404)

    # ---- GET /artistas/{id}/canciones
    def test_canciones_de_un_artista(self):
        otro = self.crear_artista("Otro")
        self.crear_cancion(self.id_artista, "Una")
        self.crear_cancion(otro, "Otra")
        r = self.client.get(f"/api/artistas/{self.id_artista}/canciones")
        self.assertEqual(r.status_code, 200)
        self.assertEqual([c["titulo"] for c in r.json()], ["Una"])

    def test_canciones_de_artista_inexistente_404(self):
        self.assertMensaje(self.client.get("/api/artistas/999/canciones"), 404)

    # ---- POST /canciones
    def test_registrar_201_devuelve_la_cancion(self):
        r = self.client.post("/api/canciones", headers=ADMIN,
                             json={"titulo": "Red Lights", "id_artista": self.id_artista})
        self.assertEqual(r.status_code, 201)
        self.assertEqual(r.json()["titulo"], "Red Lights")
        self.assertIsNone(r.json()["videoId"])

    def test_registrar_artista_inexistente_404(self):
        r = self.client.post("/api/canciones", json={"titulo": "X", "id_artista": 999}, headers=ADMIN)
        self.assertMensaje(r, 404)

    def test_registrar_sin_titulo_400(self):
        r = self.client.post("/api/canciones", json={"id_artista": self.id_artista}, headers=ADMIN)
        self.assertMensaje(r, 400)

    def test_registrar_titulo_vacio_400(self):
        r = self.client.post("/api/canciones", json={"titulo": "  ", "id_artista": self.id_artista}, headers=ADMIN)
        self.assertMensaje(r, 400)

    def test_registrar_id_artista_texto_400(self):
        r = self.client.post("/api/canciones", json={"titulo": "X", "id_artista": "uno"}, headers=ADMIN)
        self.assertMensaje(r, 400)

    def test_registrar_sin_token_401(self):
        r = self.client.post("/api/canciones", json={"titulo": "X", "id_artista": self.id_artista})
        self.assertMensaje(r, 401)

    def test_registrar_no_admin_403(self):
        r = self.client.post("/api/canciones", json={"titulo": "X", "id_artista": self.id_artista},
                             headers={"Authorization": "Bearer otro"})
        self.assertMensaje(r, 403)

    # ---- PUT /canciones/{id}
    def test_actualizar_200_devuelve_la_cancion(self):
        id_cancion = self.crear_cancion(self.id_artista)
        r = self.client.put(f"/api/canciones/{id_cancion}", headers=ADMIN,
                            json={"titulo": "Nuevo", "id_artista": self.id_artista, "url": "https://y"})
        self.assertEqual(r.status_code, 200)
        self.assertEqual((r.json()["titulo"], r.json()["url"]), ("Nuevo", "https://y"))

    def test_actualizar_cancion_inexistente_404(self):
        r = self.client.put("/api/canciones/999", json={"titulo": "X", "id_artista": self.id_artista}, headers=ADMIN)
        self.assertMensaje(r, 404)

    def test_actualizar_a_artista_inexistente_404(self):
        id_cancion = self.crear_cancion(self.id_artista)
        r = self.client.put(f"/api/canciones/{id_cancion}", json={"titulo": "X", "id_artista": 999}, headers=ADMIN)
        self.assertMensaje(r, 404)

    def test_actualizar_datos_invalidos_400(self):
        id_cancion = self.crear_cancion(self.id_artista)
        r = self.client.put(f"/api/canciones/{id_cancion}", json={"titulo": "", "id_artista": self.id_artista},
                            headers=ADMIN)
        self.assertMensaje(r, 400)

    def test_actualizar_sin_token_401(self):
        id_cancion = self.crear_cancion(self.id_artista)
        r = self.client.put(f"/api/canciones/{id_cancion}", json={"titulo": "X", "id_artista": self.id_artista})
        self.assertMensaje(r, 401)

    # ---- DELETE /canciones/{id}
    def test_eliminar_200(self):
        id_cancion = self.crear_cancion(self.id_artista)
        self.assertMensaje(self.client.delete(f"/api/canciones/{id_cancion}", headers=ADMIN), 200)
        self.assertMensaje(self.client.get(f"/api/canciones/{id_cancion}"), 404)

    def test_eliminar_no_existe_404(self):
        self.assertMensaje(self.client.delete("/api/canciones/999", headers=ADMIN), 404)

    def test_eliminar_sin_token_401(self):
        self.assertMensaje(self.client.delete("/api/canciones/1"), 401)

    def test_eliminar_no_admin_403(self):
        id_cancion = self.crear_cancion(self.id_artista)
        r = self.client.delete(f"/api/canciones/{id_cancion}", headers={"Authorization": "Bearer otro"})
        self.assertMensaje(r, 403)


if __name__ == "__main__":
    unittest.main()

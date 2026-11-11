from openapi_server.clients.remoto import existe


def existe_festival(id_festival):
    """GET /festivales/{id} en Eventos (solo si EVENTOS_URL está configurada)."""
    return existe("EVENTOS_URL", f"/festivales/{id_festival}")

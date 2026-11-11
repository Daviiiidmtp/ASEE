from openapi_server.clients.remoto import existe


def existe_espacio(id_espacio):
    """GET /espacios/{id} en Espacios (solo si ESPACIOS_URL está configurada)."""
    return existe("ESPACIOS_URL", f"/espacios/{int(id_espacio)}")

from urllib.parse import quote

from openapi_server.clients.remoto import existe


def existe_espacio(id_espacio):
    """GET /espacios/{id} en Espacios (solo si ESPACIOS_URL está configurada)."""
    return existe("ESPACIOS_URL", f"/espacios/{quote(id_espacio, safe='')}")

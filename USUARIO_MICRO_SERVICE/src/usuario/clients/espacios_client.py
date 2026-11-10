from urllib.parse import quote

import httpx2 as httpx

from usuario import config


async def alquileres_de_proveedor(id_proveedor, token):
    """Consulta al microservicio de Espacios los alquileres de un proveedor.

    Si Espacios no está configurado o no responde, devuelve una lista vacía.
    """
    if not config.ESPACIOS_URL:
        return []
    url = f"{config.ESPACIOS_URL}/proveedores/{quote(id_proveedor)}/alquileres"
    try:
        async with httpx.AsyncClient(timeout=config.TIMEOUT_REMOTO) as cliente:
            respuesta = await cliente.get(url, headers={"Authorization": f"Bearer {token}"})
        if respuesta.status_code != 200:
            return []
        datos = respuesta.json()
        return datos if isinstance(datos, list) else []
    except (httpx.HTTPError, ValueError):
        return []

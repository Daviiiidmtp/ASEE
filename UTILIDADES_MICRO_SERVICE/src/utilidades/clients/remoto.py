import httpx

from utilidades import config, errores


def obtener(nombre_servicio, base_url, ruta, token=None, params=None):
    if not base_url:
        return None
    cabeceras = {"Authorization": f"Bearer {token}"} if token else {}
    try:
        respuesta = httpx.get(f"{base_url}{ruta}", headers=cabeceras, params=params, timeout=config.REMOTE_TIMEOUT)
    except httpx.HTTPError:
        raise errores.servicio_no_disponible(nombre_servicio)
    if respuesta.status_code == 401:
        raise errores.no_autorizado()
    if respuesta.status_code == 403:
        raise errores.acceso_denegado()
    if respuesta.status_code == 404:
        return None
    if respuesta.status_code >= 400:
        raise errores.servicio_no_disponible(nombre_servicio)
    try:
        return respuesta.json()
    except ValueError:
        raise errores.servicio_no_disponible(nombre_servicio)


def lista(datos):
    return datos if isinstance(datos, list) else []

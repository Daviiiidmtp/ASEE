import logging

from utilidades import config, errores
from utilidades.clients import artista_client, espacios_client, eventos_client, usuario_client
from utilidades.repositories import estadistica_repository
from utilidades.services import calculos

log = logging.getLogger("utilidades")


def estadisticas_generales(usuario):
    festivales = eventos_client.festivales()
    entradas = eventos_client.entradas(usuario.token)
    validas = calculos.entradas_validas(entradas)
    resultado = [{
        "id": "total",
        "metrica": "Totales de todos los festivales",
        "evento_correspondiente": "Todos los festivales",
        "volumen_de_visitas": len(validas),
        "volumen_de_ventas_e_ingresos": calculos.ingresos(validas),
    }]
    for grupo in calculos.agrupar_por_festival(festivales, entradas):
        resultado.append({
            "id": str(grupo["id_festival"]),
            "metrica": "Entradas vendidas e ingresos",
            "evento_correspondiente": grupo["evento_correspondiente"],
            "volumen_de_visitas": grupo["volumen_de_visitas"],
            "volumen_de_ventas_e_ingresos": grupo["volumen_de_ventas_e_ingresos"],
        })
    for item in resultado:
        estadistica_repository.guardar(item["id"], item)
    return [{k: v for k, v in item.items() if k != "id"} for item in resultado]


def estadistica_por_id(id_estadistica):
    estadistica = estadistica_repository.buscar(id_estadistica)
    if estadistica is None:
        raise errores.no_encontrado("Estadística no encontrada")
    return estadistica


def _entradas_publicas():
    if not config.SERVICE_TOKEN:
        return []
    try:
        return eventos_client.entradas(config.SERVICE_TOKEN)
    except errores.ErrorApi as error:
        if error.estado in (401, 403):
            log.warning("SERVICE_TOKEN rechazado por Eventos: no se cuentan asistentes")
            return []
        raise


def estadisticas_festivales():
    festivales = eventos_client.festivales()
    entradas = _entradas_publicas()
    artistas = artista_client.artistas()
    horarios = artista_client.horarios()
    return [{
        "numero_de_festivales": len(festivales),
        "numero_de_artistas": len(artistas),
        "numero_de_asistentes": len(calculos.entradas_validas(entradas)),
        "numero_de_escenarios": calculos.contar_escenarios(horarios),
    }]


def estadisticas_administrativas(usuario):
    festivales = eventos_client.festivales()
    validas = calculos.entradas_validas(eventos_client.entradas(usuario.token))

    alquileres = []
    for espacio in espacios_client.espacios():
        id_espacio = espacio.get("id") or espacio.get("id_espacio")
        if id_espacio is not None:
            alquileres.extend(espacios_client.alquileres_de_espacio(id_espacio, usuario.token))
    con_alquiler = calculos.proveedores_con_alquiler(alquileres)

    if usuario_client.configurado():
        proveedores_activos = sum(
            1
            for p in usuario_client.proveedores(usuario.token)
            if p.get("estado", "activo") == "activo"
            and ({str(p.get("id", "")).lower(), str(p.get("email", "")).lower()} & con_alquiler)
        )
    else:
        proveedores_activos = len(con_alquiler)

    return [{
        "volumen_de_visitas": len(validas),
        "volumen_de_ventas_e_ingresos": calculos.ingresos(validas),
        "proveedores_activos": proveedores_activos,
        "eventos_registrados": len(festivales),
    }]


def estadisticas_por_evento(usuario):
    festivales = eventos_client.festivales()
    entradas = eventos_client.entradas(usuario.token)
    return calculos.agrupar_por_festival(festivales, entradas)

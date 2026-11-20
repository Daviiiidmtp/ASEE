from utilidades.clients import artista_client, eventos_client, usuario_client
from utilidades.services import calculos


def estadisticas_generales(usuario):
    festivales = eventos_client.festivales()
    entradas = eventos_client.entradas(usuario.token)
    validas = calculos.entradas_validas(entradas)
    resultado = [{
        "metrica": "Totales de todos los festivales",
        "evento_correspondiente": "Todos los festivales",
        "volumen_de_visitas": len(validas),
        "volumen_de_ventas_e_ingresos": calculos.ingresos(validas),
    }]
    for grupo in calculos.agrupar_por_festival(festivales, entradas):
        resultado.append({
            "metrica": "Entradas vendidas e ingresos",
            "evento_correspondiente": grupo["evento_correspondiente"],
            "volumen_de_visitas": grupo["volumen_de_visitas"],
            "volumen_de_ventas_e_ingresos": grupo["volumen_de_ventas_e_ingresos"],
        })
    return resultado


def estadisticas_festivales():
    # Pública: los asistentes salen del contador entradas_vendidas que Eventos da en cada
    # festival, así que no hace falta leer las entradas (que requieren token)
    festivales = eventos_client.festivales()
    artistas = artista_client.artistas()
    horarios = artista_client.horarios()
    return [{
        "numero_de_festivales": len(festivales),
        "numero_de_artistas": len(artistas),
        "numero_de_asistentes": calculos.asistentes(festivales),
        "numero_de_escenarios": calculos.contar_escenarios(horarios),
    }]


def estadisticas_administrativas(usuario):
    festivales = eventos_client.festivales()
    validas = calculos.entradas_validas(eventos_client.entradas(usuario.token))

    # Usuario ya da, por cada proveedor, su estado y sus alquileres activos (los consulta él a Espacios)
    proveedores_activos = calculos.proveedores_activos(usuario_client.proveedores(usuario.token))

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

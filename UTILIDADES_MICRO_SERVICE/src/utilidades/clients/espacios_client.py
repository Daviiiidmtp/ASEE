from utilidades import config
from utilidades.clients.remoto import lista, obtener


def espacios():
    return lista(obtener("Espacios", config.ESPACIOS_URL, "/espacios"))


def alquileres_de_espacio(id_espacio, token):
    return lista(obtener("Espacios", config.ESPACIOS_URL, f"/espacios/{id_espacio}/alquileres", token))

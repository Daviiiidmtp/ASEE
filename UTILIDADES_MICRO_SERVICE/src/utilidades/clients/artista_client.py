from utilidades import config
from utilidades.clients.remoto import lista, obtener


def artistas():
    return lista(obtener("Artista", config.ARTISTAS_URL, "/artistas"))


def horarios():
    return lista(obtener("Artista", config.ARTISTAS_URL, "/horarios"))

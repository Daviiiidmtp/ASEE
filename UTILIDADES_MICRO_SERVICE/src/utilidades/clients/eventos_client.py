from utilidades import config
from utilidades.clients.remoto import lista, obtener


def festivales():
    return lista(obtener("Eventos", config.EVENTOS_URL, "/festivales"))


def entradas(token):
    return lista(obtener("Eventos", config.EVENTOS_URL, "/entradas", token))

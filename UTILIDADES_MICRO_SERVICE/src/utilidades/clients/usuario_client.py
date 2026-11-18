from utilidades import config
from utilidades.clients.remoto import lista, obtener


def configurado():
    return bool(config.USUARIO_URL)


def usuario_del_token(token):
    return obtener("Usuario", config.USUARIO_URL, "/users", token)


def proveedores(token):
    return lista(obtener("Usuario", config.USUARIO_URL, "/users/proveedores", token))

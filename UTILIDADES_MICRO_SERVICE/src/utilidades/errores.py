class ErrorApi(Exception):
    def __init__(self, estado, mensaje):
        super().__init__(mensaje)
        self.estado = estado
        self.mensaje = mensaje


def no_autorizado(mensaje="No autorizado"):
    return ErrorApi(401, mensaje)


def acceso_denegado(mensaje="Acceso denegado"):
    return ErrorApi(403, mensaje)


def no_encontrado(mensaje):
    return ErrorApi(404, mensaje)


def peticion_invalida(mensaje):
    return ErrorApi(400, mensaje)


def servicio_no_disponible(servicio):
    return ErrorApi(503, f"El microservicio de {servicio} no está disponible")

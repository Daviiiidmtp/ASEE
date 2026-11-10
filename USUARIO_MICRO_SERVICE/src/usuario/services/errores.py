class ErrorServicio(Exception):
    """Error de negocio. El controlador lo convierte en una respuesta HTTP."""

    def __init__(self, status_code, detalle):
        super().__init__(detalle)
        self.status_code = status_code
        self.detalle = detalle


class NoEncontrado(ErrorServicio):
    def __init__(self, detalle="Usuario no encontrado"):
        super().__init__(404, detalle)


class AccesoDenegado(ErrorServicio):
    def __init__(self, detalle="Acceso denegado"):
        super().__init__(403, detalle)


class PeticionInvalida(ErrorServicio):
    def __init__(self, detalle):
        super().__init__(400, detalle)


class DatosInvalidos(ErrorServicio):
    def __init__(self, detalle):
        super().__init__(422, detalle)

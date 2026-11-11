class ErrorServicio(Exception):
    """Error de negocio. El controlador lo convierte en una respuesta HTTP."""

    def __init__(self, status_code, mensaje):
        super().__init__(mensaje)
        self.status_code = status_code
        self.mensaje = mensaje


class PeticionInvalida(ErrorServicio):
    def __init__(self, mensaje):
        super().__init__(400, mensaje)


class NoEncontrado(ErrorServicio):
    def __init__(self, mensaje):
        super().__init__(404, mensaje)


class ErrorInterno(ErrorServicio):
    def __init__(self, mensaje="Error interno del servidor"):
        super().__init__(500, mensaje)

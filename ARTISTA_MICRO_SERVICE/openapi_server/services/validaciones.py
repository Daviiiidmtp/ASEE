from openapi_server.services.errores import PeticionInvalida


def es_entero(valor):
    return isinstance(valor, int) and not isinstance(valor, bool)


def es_texto(valor):
    return isinstance(valor, str) and bool(valor.strip())


def es_lista_de_textos(valor):
    return isinstance(valor, list) and all(isinstance(item, str) for item in valor)


def exigir_campos(cuerpo, obligatorios):
    if not isinstance(cuerpo, dict):
        raise PeticionInvalida("El cuerpo debe ser un objeto JSON")
    faltan = [campo for campo in obligatorios if cuerpo.get(campo) is None]
    if faltan:
        raise PeticionInvalida("Faltan campos obligatorios: " + ", ".join(faltan))

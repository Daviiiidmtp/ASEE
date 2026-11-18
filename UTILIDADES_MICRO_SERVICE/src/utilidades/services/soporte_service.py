from utilidades import errores
from utilidades.models.schemas import EstadoConsulta, Usuarios
from utilidades.repositories import soporte_repository

ABIERTAS = (EstadoConsulta.pendiente.value, EstadoConsulta.en_proceso.value)


def _perfil(usuario):
    return Usuarios.model_validate(usuario.perfil).model_dump(mode="json")


def _comprobar_acceso(consulta, usuario):
    if consulta is None:
        raise errores.no_encontrado("Consulta no encontrada")
    if not usuario.es_admin and consulta["usuario"]["email"].lower() != usuario.email:
        raise errores.acceso_denegado("No puedes acceder a esta consulta")
    return consulta


def crear(peticion, usuario):
    if usuario.es_admin:
        datos_usuario = peticion.usuario.model_dump(mode="json")
        estado = peticion.estado_consulta.value
    else:
        if peticion.usuario.email.lower() != usuario.email:
            raise errores.acceso_denegado("Solo puedes crear consultas en tu nombre")
        datos_usuario = _perfil(usuario)
        estado = EstadoConsulta.pendiente.value
    return soporte_repository.crear(datos_usuario, estado, peticion.mensaje.strip(), peticion.categoria_contacto.value)


def listar(usuario):
    return soporte_repository.listar(None if usuario.es_admin else usuario.email)


def obtener(id_consulta, usuario):
    return _comprobar_acceso(soporte_repository.buscar(id_consulta), usuario)


def actualizar(id_consulta, peticion, usuario):
    consulta = _comprobar_acceso(soporte_repository.buscar(id_consulta), usuario)
    cambios = {}
    if peticion.mensaje is not None:
        cambios["mensaje"] = peticion.mensaje.strip()
    if peticion.categoria_contacto is not None:
        cambios["categoria_contacto"] = peticion.categoria_contacto.value
    if peticion.estado_consulta is not None:
        if not usuario.es_admin:
            raise errores.acceso_denegado("Solo un administrador puede cambiar el estado")
        cambios["estado_consulta"] = peticion.estado_consulta.value
    if not cambios:
        raise errores.peticion_invalida("No se ha indicado ningún cambio")
    if not usuario.es_admin and consulta["estado_consulta"] not in ABIERTAS:
        raise errores.peticion_invalida("La consulta ya está resuelta o cerrada")
    return soporte_repository.actualizar(id_consulta, cambios)

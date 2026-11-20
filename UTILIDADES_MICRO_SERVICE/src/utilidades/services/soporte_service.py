from utilidades import errores
from utilidades.models.schemas import EstadoConsulta, Usuarios
from utilidades.repositories import soporte_repository


def _perfil(usuario):
    datos = Usuarios.model_validate(usuario.perfil).model_dump(mode="json")
    # El email se guarda en minúsculas, igual que se busca al listar las consultas del usuario
    datos["email"] = datos["email"].lower()
    return datos


def _comprobar_acceso(consulta, usuario):
    if consulta is None:
        raise errores.no_encontrado("Consulta no encontrada")
    if not usuario.es_admin and consulta["usuario"]["email"].lower() != usuario.email:
        raise errores.acceso_denegado("No puedes acceder a esta consulta")
    return consulta


def crear(peticion, usuario):
    # La consulta es siempre del usuario del token (sus datos salen de Usuario) y empieza pendiente
    return soporte_repository.crear(
        _perfil(usuario), EstadoConsulta.pendiente.value, peticion.mensaje.strip(), peticion.categoria_contacto.value
    )


def listar(usuario):
    return soporte_repository.listar(None if usuario.es_admin else usuario.email)


def obtener(id_consulta, usuario):
    return _comprobar_acceso(soporte_repository.buscar(id_consulta), usuario)


def cambiar_estado(id_consulta, estado):
    if soporte_repository.buscar(id_consulta) is None:
        raise errores.no_encontrado("Consulta no encontrada")
    return soporte_repository.actualizar(id_consulta, {"estado_consulta": estado.value})

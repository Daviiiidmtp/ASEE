from openapi_server.controllers._respuestas import maneja_errores, respuesta
from openapi_server.database import sesion
from openapi_server.repositories.artista_repository import ArtistaRepository
from openapi_server.repositories.horario_repository import HorarioRepository
from openapi_server.security.auth import admin_required
from openapi_server.services.horario_service import HorarioService


def _servicio(db):
    return HorarioService(HorarioRepository(db), ArtistaRepository(db))


@maneja_errores
def obtener_horarios(id_festival=None, id_artista=None):
    with sesion() as db:
        return respuesta(_servicio(db).listar(id_festival, id_artista))


@maneja_errores
def obtener_horario_por_id(id_horario):
    with sesion() as db:
        return respuesta(_servicio(db).obtener(id_horario))


@admin_required
@maneja_errores
def registrar_horario(body):
    with sesion() as db:
        return respuesta(_servicio(db).registrar(body), 201)


@admin_required
@maneja_errores
def actualizar_horario(id_horario, body):
    with sesion() as db:
        return respuesta(_servicio(db).actualizar(id_horario, body))


@admin_required
@maneja_errores
def eliminar_horario(id_horario):
    with sesion() as db:
        return respuesta(_servicio(db).eliminar(id_horario))

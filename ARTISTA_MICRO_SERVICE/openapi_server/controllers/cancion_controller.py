from openapi_server.controllers._respuestas import maneja_errores, respuesta
from openapi_server.database import sesion
from openapi_server.repositories.artista_repository import ArtistaRepository
from openapi_server.repositories.cancion_repository import CancionRepository
from openapi_server.security.auth import admin_required
from openapi_server.services.cancion_service import CancionService


def _servicio(db):
    return CancionService(CancionRepository(db), ArtistaRepository(db))


@maneja_errores
def obtener_canciones():
    with sesion() as db:
        return respuesta(_servicio(db).listar())


@maneja_errores
def obtener_cancion_por_id(id_cancion):
    with sesion() as db:
        return respuesta(_servicio(db).obtener(id_cancion))


@maneja_errores
def obtener_canciones_por_artista(id_artista):
    with sesion() as db:
        return respuesta(_servicio(db).listar_por_artista(id_artista))


@admin_required
@maneja_errores
def registrar_cancion(body):
    with sesion() as db:
        return respuesta(_servicio(db).registrar(body), 201)


@admin_required
@maneja_errores
def actualizar_cancion(id_cancion, body):
    with sesion() as db:
        return respuesta(_servicio(db).actualizar(id_cancion, body))


@admin_required
@maneja_errores
def eliminar_cancion(id_cancion):
    with sesion() as db:
        return respuesta(_servicio(db).eliminar(id_cancion))

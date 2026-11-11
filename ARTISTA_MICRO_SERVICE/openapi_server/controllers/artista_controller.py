from openapi_server.controllers._respuestas import maneja_errores, respuesta
from openapi_server.database import sesion
from openapi_server.repositories.artista_repository import ArtistaRepository
from openapi_server.security.auth import admin_required
from openapi_server.services.artista_service import ArtistaService


def _servicio(db):
    return ArtistaService(ArtistaRepository(db))


@maneja_errores
def obtener_artistas():
    with sesion() as db:
        return respuesta(_servicio(db).listar())


@maneja_errores
def obtener_artista_por_id(id_artista):
    with sesion() as db:
        return respuesta(_servicio(db).obtener(id_artista))


@admin_required
@maneja_errores
def registrar_artista(body):
    with sesion() as db:
        return respuesta(_servicio(db).registrar(body), 201)


@admin_required
@maneja_errores
def actualizar_artista(id_artista, body):
    with sesion() as db:
        return respuesta(_servicio(db).actualizar(id_artista, body))


@admin_required
@maneja_errores
def eliminar_artista(id_artista):
    with sesion() as db:
        return respuesta(_servicio(db).eliminar(id_artista))

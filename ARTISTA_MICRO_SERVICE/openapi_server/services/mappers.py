"""Conversión de entidades de la base de datos a los DTO de la especificación."""
from openapi_server.models.dto import Artista, Cancion, Horario
from openapi_server.models.entities import ArtistaDB, CancionDB, HorarioDB


def artista_a_dto(artista: ArtistaDB):
    return Artista(
        id_artista=artista.id_artista,
        nombre=artista.nombre,
        imgUrl=artista.img_url,
        redes_sociales=list(artista.redes_sociales or []),
        genero_musical=list(artista.genero_musical or []),
    )


def cancion_a_dto(cancion: CancionDB):
    return Cancion(
        id_cancion=cancion.id_cancion,
        titulo=cancion.titulo,
        id_artista=cancion.id_artista,
        videoId=cancion.video_id,
        url=cancion.url,
    )


def horario_a_dto(horario: HorarioDB):
    return Horario(
        id_horario=horario.id_horario,
        id_festival=horario.id_festival,
        id_espacio=str(horario.id_espacio),
        id_artista=horario.id_artista,
        stage=horario.stage,
        hora=horario.hora,
    )

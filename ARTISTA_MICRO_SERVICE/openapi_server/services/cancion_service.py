from openapi_server.models.dto import CancionRequest, Mensaje
from openapi_server.models.entities import CancionDB
from openapi_server.repositories.artista_repository import ArtistaRepository
from openapi_server.repositories.cancion_repository import CancionRepository
from openapi_server.services.errores import NoEncontrado, PeticionInvalida
from openapi_server.services.mappers import cancion_a_dto
from openapi_server.services.validaciones import es_entero, es_texto, exigir_campos

NO_ENCONTRADA = "Canción no encontrada"
ARTISTA_NO_ENCONTRADO = "Artista no encontrado"


def _validar(cuerpo):
    exigir_campos(cuerpo, ["titulo", "id_artista"])
    if not es_texto(cuerpo["titulo"]):
        raise PeticionInvalida("El título es obligatorio")
    if not es_entero(cuerpo["id_artista"]):
        raise PeticionInvalida("id_artista debe ser un entero")
    for campo in ("videoId", "url"):
        valor = cuerpo.get(campo)
        if valor is not None and not isinstance(valor, str):
            raise PeticionInvalida(f"{campo} debe ser una cadena")
    return CancionRequest.from_dict(cuerpo)


class CancionService:
    def __init__(self, repositorio: CancionRepository, artistas: ArtistaRepository):
        self.repositorio = repositorio
        self.artistas = artistas

    def _buscar(self, id_cancion):
        cancion = self.repositorio.buscar(id_cancion)
        if cancion is None:
            raise NoEncontrado(NO_ENCONTRADA)
        return cancion

    def _exigir_artista(self, id_artista):
        if not self.artistas.existe(id_artista):
            raise NoEncontrado(ARTISTA_NO_ENCONTRADO)

    def listar(self):
        return [cancion_a_dto(c) for c in self.repositorio.listar()]

    def listar_por_artista(self, id_artista):
        self._exigir_artista(id_artista)
        return [cancion_a_dto(c) for c in self.repositorio.listar_por_artista(id_artista)]

    def obtener(self, id_cancion):
        return cancion_a_dto(self._buscar(id_cancion))

    def registrar(self, cuerpo):
        peticion = _validar(cuerpo)
        self._exigir_artista(peticion.id_artista)
        cancion = self.repositorio.crear(CancionDB(
            titulo=peticion.titulo,
            video_id=peticion.videoId,
            url=peticion.url,
            id_artista=peticion.id_artista,
        ))
        return cancion_a_dto(cancion)

    def actualizar(self, id_cancion, cuerpo):
        peticion = _validar(cuerpo)
        # Primero la canción (404 propio) y luego el artista destino.
        cancion = self._buscar(id_cancion)
        self._exigir_artista(peticion.id_artista)
        cancion.titulo = peticion.titulo
        cancion.video_id = peticion.videoId
        cancion.url = peticion.url
        cancion.id_artista = peticion.id_artista
        return cancion_a_dto(self.repositorio.guardar(cancion))

    def eliminar(self, id_cancion):
        self.repositorio.eliminar(self._buscar(id_cancion))
        return Mensaje("Canción eliminada correctamente")

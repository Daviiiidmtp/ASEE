import logging
import re

from openapi_server.clients.espacios_client import existe_espacio
from openapi_server.clients.eventos_client import existe_festival
from openapi_server.clients.remoto import ServicioNoDisponible
from openapi_server.models.dto import HorarioRequest, Mensaje
from openapi_server.models.entities import HorarioDB
from openapi_server.repositories.artista_repository import ArtistaRepository
from openapi_server.repositories.horario_repository import HorarioDuplicado, HorarioRepository
from openapi_server.services.errores import ErrorInterno, NoEncontrado, PeticionInvalida
from openapi_server.services.mappers import horario_a_dto
from openapi_server.services.validaciones import es_entero, es_texto, exigir_campos

logger = logging.getLogger(__name__)

OBLIGATORIOS = ["id_festival", "id_espacio", "id_artista", "stage", "hora"]
DUPLICADO = "Ya existe un horario para ese artista, festival y espacio"
NO_ENCONTRADO = "Horario no encontrado"
HORA = re.compile(r"^([01][0-9]|2[0-3]):[0-5][0-9]$")  # HH:MM, igual que la especificación


def _validar_formato(cuerpo):
    exigir_campos(cuerpo, OBLIGATORIOS)
    if not all(es_entero(cuerpo[c]) and cuerpo[c] >= 1 for c in ("id_festival", "id_artista")):
        raise PeticionInvalida("Los identificadores deben ser enteros mayores que 0")
    if not es_texto(cuerpo["id_espacio"]):
        raise PeticionInvalida("El id_espacio es obligatorio")
    if not es_texto(cuerpo["stage"]):
        raise PeticionInvalida("El stage es obligatorio")
    if not es_texto(cuerpo["hora"]) or not HORA.match(cuerpo["hora"]):
        raise PeticionInvalida("La hora debe tener el formato HH:MM")
    return HorarioRequest.from_dict(cuerpo)


class HorarioService:
    def __init__(self, repositorio: HorarioRepository, artistas: ArtistaRepository):
        self.repositorio = repositorio
        self.artistas = artistas

    def _buscar(self, id_horario):
        horario = self.repositorio.buscar(id_horario)
        if horario is None:
            raise NoEncontrado(NO_ENCONTRADO)
        return horario

    def _validar(self, cuerpo):
        """Primero formato (400), después existencia de recursos (404)."""
        peticion = _validar_formato(cuerpo)
        if not self.artistas.existe(peticion.id_artista):
            raise NoEncontrado("Artista no encontrado")
        # Comprobaciones síncronas opcionales (solo si EVENTOS_URL / ESPACIOS_URL
        # están configuradas): Artista -> Eventos y Artista -> Espacios.
        try:
            if existe_festival(peticion.id_festival) is False:
                raise NoEncontrado("Festival no encontrado")
            if existe_espacio(peticion.id_espacio) is False:
                raise NoEncontrado("Espacio no encontrado")
        except ServicioNoDisponible as error:
            logger.exception("Microservicio de Eventos/Espacios no disponible")
            raise ErrorInterno() from error
        return peticion

    def _guardar(self, guardar, horario):
        try:
            return horario_a_dto(guardar(horario))
        except HorarioDuplicado as error:
            raise PeticionInvalida(DUPLICADO) from error

    def listar(self, id_festival=None, id_artista=None):
        return [horario_a_dto(h) for h in self.repositorio.listar(id_festival, id_artista)]

    def obtener(self, id_horario):
        return horario_a_dto(self._buscar(id_horario))

    def registrar(self, cuerpo):
        peticion = self._validar(cuerpo)
        horario = HorarioDB(
            id_festival=peticion.id_festival,
            id_espacio=peticion.id_espacio,
            id_artista=peticion.id_artista,
            stage=peticion.stage,
            hora=peticion.hora,
        )
        return self._guardar(self.repositorio.crear, horario)

    def actualizar(self, id_horario, cuerpo):
        horario = self._buscar(id_horario)
        peticion = self._validar(cuerpo)
        horario.id_festival = peticion.id_festival
        horario.id_espacio = peticion.id_espacio
        horario.id_artista = peticion.id_artista
        horario.stage = peticion.stage
        horario.hora = peticion.hora
        return self._guardar(self.repositorio.guardar, horario)

    def eliminar(self, id_horario):
        self.repositorio.eliminar(self._buscar(id_horario))
        return Mensaje("Horario eliminado correctamente")

from openapi_server.models.dto import ArtistaRegistradoResponse, ArtistaRequest, Mensaje
from openapi_server.models.entities import ArtistaDB
from openapi_server.repositories.artista_repository import ArtistaRepository
from openapi_server.services.errores import NoEncontrado, PeticionInvalida
from openapi_server.services.mappers import artista_a_dto
from openapi_server.services.validaciones import es_lista_de_textos, es_texto, exigir_campos

NO_ENCONTRADO = "Artista no encontrado"


def _validar(cuerpo):
    exigir_campos(cuerpo, ["nombre"])
    if not es_texto(cuerpo["nombre"]):
        raise PeticionInvalida("El nombre es obligatorio")
    img_url = cuerpo.get("imgUrl")
    if img_url is not None and not isinstance(img_url, str):
        raise PeticionInvalida("imgUrl debe ser una cadena")
    for campo in ("redes_sociales", "genero_musical"):
        if not es_lista_de_textos(cuerpo.get(campo, [])):
            raise PeticionInvalida(f"{campo} debe ser una lista de cadenas")
    return ArtistaRequest.from_dict(cuerpo)


class ArtistaService:
    def __init__(self, repositorio: ArtistaRepository):
        self.repositorio = repositorio

    def _buscar(self, id_artista):
        artista = self.repositorio.buscar(id_artista)
        if artista is None:
            raise NoEncontrado(NO_ENCONTRADO)
        return artista

    def listar(self):
        return [artista_a_dto(a) for a in self.repositorio.listar()]

    def obtener(self, id_artista):
        return artista_a_dto(self._buscar(id_artista))

    def registrar(self, cuerpo):
        peticion = _validar(cuerpo)
        artista = self.repositorio.crear(ArtistaDB(
            nombre=peticion.nombre,
            img_url=peticion.imgUrl,
            redes_sociales=peticion.redes_sociales,
            genero_musical=peticion.genero_musical,
        ))
        return ArtistaRegistradoResponse(
            mensaje="Artista registrado con éxito",
            id_artista=artista.id_artista,
        )

    def actualizar(self, id_artista, cuerpo):
        peticion = _validar(cuerpo)
        artista = self._buscar(id_artista)
        artista.nombre = peticion.nombre
        artista.img_url = peticion.imgUrl
        artista.redes_sociales = peticion.redes_sociales
        artista.genero_musical = peticion.genero_musical
        self.repositorio.guardar(artista)
        return Mensaje("Artista actualizado con éxito")

    def eliminar(self, id_artista):
        self.repositorio.eliminar(self._buscar(id_artista))
        return Mensaje("Artista eliminado correctamente")

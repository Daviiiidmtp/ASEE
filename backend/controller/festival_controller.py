from fastapi import APIRouter, Depends, HTTPException
from typing import List
from model.dto.festival_dto import FestivalDTO
from model.factory.factory_dao import DAOFactory
from sqlalchemy.orm import Session
from config.database import get_db
from model.entities.Espacios import Espacios
from model.entities.Alquileres import Alquileres
from model.entities.Usuarios import Usuarios

from model.dto.slot_dto import SlotDTO
from model.dto.artista_dto import ArtistaDTO

router = APIRouter(prefix="/api/festivales", tags=["Festivales"])

@router.get("/", response_model=List[FestivalDTO], summary="Obtener todos los festivales")
def get_festivales():
    dao = DAOFactory.get_festival_dao()
    return dao.obtener_todos()

@router.get("/calendario", summary="Obtener el calendario de festivales")
def get_calendario():
    dao = DAOFactory.get_festival_dao()
    festivales = dao.obtener_todos()
    
    return [{"id": f.id, "titulo": f.titulo, "fechas": f.fechas} for f in festivales]


@router.get("/estadisticas", summary="Obtener estadísticas de festivales")
def get_estadisticas_festivales():
    dao = DAOFactory.get_festival_dao()
    return dao.obtener_estadisticas()


@router.get("/buscar", response_model=List[FestivalDTO], summary="Buscar festivales por filtros")
def buscar_festivales(q: str = "", fecha: str = "", ubicacion: str = ""):
    dao = DAOFactory.get_festival_dao()
    return dao.buscar(texto=q, fecha=fecha, ubicacion=ubicacion)

@router.get("/{id}", response_model=FestivalDTO, summary="Obtener detalle de un festival")
def get_festival(id: str):
    dao = DAOFactory.get_festival_dao()
    f = dao.obtener_por_id(id)
    if not f: raise HTTPException(status_code=404, detail="Festival no encontrado")
    return f

@router.get("/{id}/artistas", summary="Obtener listado de artistas")
def get_artistas(id: str):
    dao = DAOFactory.get_festival_dao()
    f = dao.obtener_por_id(id)
    if not f: raise HTTPException(status_code=404, detail="Festival no encontrado")
    
    # Extraemos los artistas buscando dentro de la lista de horarios
    artistas_set = set()
    for stage in f.horarios:
        for act in stage.get("acts", []):
            if "artist" in act:
                artistas_set.add(act["artist"])
                
    return {"artistas": list(artistas_set)}

@router.get("/{id}/horarios", summary="Obtener la escaleta de un festival")
def get_horarios(id: str):
    dao = DAOFactory.get_festival_dao() 
    f = dao.obtener_por_id(id)
    if not f: raise HTTPException(status_code=404, detail="Festival no encontrado")
    return {"horarios": f.horarios}

@router.get("/{id}/servicios", summary="Obtener los servicios de un festival")
def get_servicios(id: str):
    dao = DAOFactory.get_festival_dao()
    f = dao.obtener_por_id(id)
    if not f: raise HTTPException(status_code=404, detail="Festival no encontrado")
    return {"servicios": f.servicios}

@router.get("/{id}/pases", summary="Obtener pases y precios")
def get_pases(id: str):
    dao = DAOFactory.get_festival_dao()
    f = dao.obtener_por_id(id)
    if not f: raise HTTPException(status_code=404, detail="Festival no encontrado")
    return {"pases": f.precios}

@router.post("/", summary="Crear un nuevo festival (Admin)")
def crear_festival(datos: FestivalDTO):
    festival_dao = DAOFactory.get_festival_dao()
    slot_dao = DAOFactory.get_slot_dao()
    artista_dao = DAOFactory.get_artista_dao()

    # 1. Separamos los horarios del DTO para registrar primero el festival base
    horarios = datos.horarios
    
    # Creamos una copia del festival con horarios vacíos para la tabla principal de festivales
    festival_base = FestivalDTO(
        id=datos.id,
        titulo=datos.titulo,
        pais=datos.pais,
        ubicacion=datos.ubicacion,
        fechas=datos.fechas,
        desc=datos.desc,
        img=datos.img,
        tagsBusqueda=datos.tagsBusqueda,
        precios=datos.precios,
        servicios=datos.servicios,
        horarios=[]
    )
    
    nuevo_festival = festival_dao.crear(festival_base)
    if not nuevo_festival:
        raise HTTPException(status_code=400, detail="No se pudo crear el festival")

    # 2. Procesamos los horarios, escenarios y artistas utilizando sus respectivos DAOs
    if horarios:
        for stage_info in horarios:
            escenario_nombre = stage_info.get("stage")
            acts = stage_info.get("acts", [])
            for act in acts:
                nombre_artista = act.get("artist")
                horario_str = act.get("time")
                if not nombre_artista:
                    continue
                
                # Buscamos o creamos el artista de forma flexible
                artista_dto = artista_dao.obtener_por_nombre(nombre_artista)
                if not artista_dto:
                    artista_dto = artista_dao.crear(ArtistaDTO(nombre=nombre_artista))
                
                # Creamos el slot asociado pasándole el SlotDTO directamente
                slot_dao.crear(SlotDTO(
                    festival_id=nuevo_festival.id,
                    artista_id=artista_dto.id,
                    escenario=escenario_nombre,
                    horario=horario_str
                ))

    # 3. Retornamos la respuesta personalizada con el mensaje y el id
    return {"mensaje": "Creado correctamente", "id": nuevo_festival.id}

@router.put("/{id}", response_model=FestivalDTO, summary="Actualizar un festival")
def update_festival(id: str, festival: FestivalDTO):
    festival_dao = DAOFactory.get_festival_dao()
    slot_dao = DAOFactory.get_slot_dao()
    artista_dao = DAOFactory.get_artista_dao()

    # 1. Actualizamos los datos principales del festival
    data_dict = festival.dict()
    horarios = data_dict.pop("horarios", [])
    
    festival_base = FestivalDTO(**data_dict, horarios=[])
    actualizado = festival_dao.actualizar(id, festival_base)
    if not actualizado:
        raise HTTPException(status_code=404, detail="Festival no encontrado para actualizar")

    # 2. Limpiamos los slots antiguos e insertamos los nuevos
    slot_dao.eliminar_por_festival(id)
    if horarios:
        for stage_info in horarios:
            escenario_nombre = stage_info.get("stage")
            acts = stage_info.get("acts", [])
            for act in acts:
                nombre_artista = act.get("artist")
                horario_str = act.get("time")
                if not nombre_artista:
                    continue
                
                artista_dto = artista_dao.obtener_por_nombre(nombre_artista)
                if not artista_dto:
                    artista_dto = artista_dao.crear(ArtistaDTO(nombre=nombre_artista))
                
                slot_dao.crear(SlotDTO(
                    festival_id=id,
                    artista_id=artista_dto.id,
                    escenario=escenario_nombre,
                    horario=horario_str
                ))

    return festival_dao.obtener_por_id(id)
@router.delete("/{id}", summary="Eliminar un festival")
def delete_festival(id: str):
    dao = DAOFactory.get_festival_dao()
    # Llamamos al DAO para que borre
    eliminado = dao.eliminar(id)
    
    if not eliminado:
        raise HTTPException(status_code=404, detail="Error: Festival no encontrado para eliminar")
        
    return {"mensaje": f"Festival con ID {id} eliminado correctamente"}

@router.get("/{id_festival}/proveedores")
def obtener_proveedores_del_evento(id_festival: str, db: Session = Depends(get_db)):
    # Buscamos los alquileres aprobados para este festival concreto
    alquileres = db.query(Alquileres, Espacios, Usuarios).join(
        Espacios, Alquileres.espacio_id == Espacios.espacio_id
    ).join(
        Usuarios, Alquileres.proveedor_id == Usuarios.email 
    ).filter(
        Alquileres.evento_id == id_festival,
        Alquileres.estado == 'aprobado'
    ).all()

    resultado = []
    for alquiler, espacio, proveedor in alquileres:
        resultado.append({
            "proveedor_nombre": proveedor.nombre,
            "servicio_tipo": espacio.tipo,
            "descripcion": proveedor.desc_servicio if hasattr(proveedor, 'desc_servicio') else "Servicio oficial",
            "ubicacion_parcela": espacio.ubicacion
        })
    
    return resultado
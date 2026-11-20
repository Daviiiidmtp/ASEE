from typing import List

from fastapi import APIRouter, Depends, Path

from utilidades.models.schemas import EstadoConsultaRequest, Soporte, SoporteRequest
from utilidades.security.auth import admin_actual, usuario_actual
from utilidades.services import soporte_service

router = APIRouter(prefix="/soporte", tags=["Soporte"])


@router.get("", response_model=List[Soporte], operation_id="obtener_consultas_soporte")
def obtener_consultas_soporte(usuario=Depends(usuario_actual)):
    return soporte_service.listar(usuario)


@router.post("", response_model=Soporte, status_code=201, operation_id="crear_consulta_soporte")
def crear_consulta_soporte(peticion: SoporteRequest, usuario=Depends(usuario_actual)):
    return soporte_service.crear(peticion, usuario)


@router.get("/{id_consulta}", response_model=Soporte, operation_id="obtener_consulta_soporte_por_id")
def obtener_consulta_soporte_por_id(id_consulta: int = Path(ge=1), usuario=Depends(usuario_actual)):
    return soporte_service.obtener(id_consulta, usuario)


@router.put("/{id_consulta}", response_model=Soporte, operation_id="actualizar_consulta_soporte")
def actualizar_consulta_soporte(peticion: EstadoConsultaRequest, id_consulta: int = Path(ge=1), usuario=Depends(admin_actual)):
    # Solo el administrador cambia el estado; el mensaje y la categoría no se modifican
    return soporte_service.cambiar_estado(id_consulta, peticion.estado_consulta)

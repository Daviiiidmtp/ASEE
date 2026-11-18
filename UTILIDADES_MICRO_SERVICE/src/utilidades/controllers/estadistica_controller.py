from typing import List

from fastapi import APIRouter, Depends

from utilidades.models.schemas import (
    Estadisticas, EstadisticasAdministrativas, EstadisticasFestival, EstadisticasVentasPorEvento,
)
from utilidades.security.auth import admin_actual
from utilidades.services import estadistica_service

router = APIRouter(prefix="/estadisticas", tags=["Estadísticas"])


@router.get("", response_model=List[Estadisticas], operation_id="obtener_estadisticas")
def obtener_estadisticas(usuario=Depends(admin_actual)):
    return estadistica_service.estadisticas_generales(usuario)


@router.get("/festivales", response_model=List[EstadisticasFestival], operation_id="obtener_estadisticas_festivales")
def obtener_estadisticas_festivales():
    return estadistica_service.estadisticas_festivales()


@router.get("/administrativas", response_model=List[EstadisticasAdministrativas], operation_id="obtener_estadisticas_admin")
def obtener_estadisticas_admin(usuario=Depends(admin_actual)):
    return estadistica_service.estadisticas_administrativas(usuario)


@router.get("/eventos", response_model=List[EstadisticasVentasPorEvento], operation_id="obtener_estadisticas_eventos")
def obtener_estadisticas_eventos(usuario=Depends(admin_actual)):
    return estadistica_service.estadisticas_por_evento(usuario)


@router.get("/{id_estadistica}", response_model=Estadisticas, operation_id="obtener_estadistica_por_id")
def obtener_estadistica_por_id(id_estadistica: str, usuario=Depends(admin_actual)):
    return estadistica_service.estadistica_por_id(id_estadistica)

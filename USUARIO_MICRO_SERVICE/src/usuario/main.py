from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.openapi.utils import get_openapi
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse

from usuario import config
from usuario.controllers.administrador_controller import router as administrador_router
from usuario.controllers.usuario_controller import router as usuario_router
from usuario.database import crear_tablas
from usuario.models import dto
from usuario.services.errores import ErrorServicio


@asynccontextmanager
async def lifespan(app):
    crear_tablas()
    yield


app = FastAPI(
    title="API de Autenticación y Gestión de Usuarios",
    description="Microservicio de Usuario de Subsonic Festival.",
    version="0.0.1",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=config.CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.exception_handler(ErrorServicio)
async def manejar_error_servicio(request: Request, error: ErrorServicio):
    return JSONResponse(status_code=error.status_code, content={"detail": error.detalle})


app.include_router(administrador_router, prefix="/api")
app.include_router(usuario_router, prefix="/api")


def _openapi():
    """Documentación de /docs con todos los DTO como en components/schemas de la especificación."""
    if app.openapi_schema:
        return app.openapi_schema
    esquema = get_openapi(title=app.title, version=app.version, description=app.description, routes=app.routes)
    componentes = esquema.setdefault("components", {}).setdefault("schemas", {})
    for modelo in dto.TODOS:
        definicion = modelo.model_json_schema(ref_template="#/components/schemas/{model}", mode="serialization")
        componentes.update(definicion.pop("$defs", {}))
        componentes.setdefault(modelo.__name__, definicion)
    app.openapi_schema = esquema
    return esquema


app.openapi = _openapi

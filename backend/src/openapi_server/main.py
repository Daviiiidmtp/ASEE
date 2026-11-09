from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from openapi_server import config
from openapi_server.apis.administrador_api import router as AdministradorApiRouter
from openapi_server.apis.usuario_api import router as UsuarioApiRouter
from openapi_server.database import crear_tablas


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

app.include_router(AdministradorApiRouter, prefix="/api")
app.include_router(UsuarioApiRouter, prefix="/api")

import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from pymongo.errors import PyMongoError

from utilidades import config
from utilidades.controllers import estadistica_controller, soporte_controller
from utilidades.database import crear_indices
from utilidades.errores import ErrorApi
from utilidades.security.auth import avisar_si_falta_usuario

logging.basicConfig(level=logging.INFO)
log = logging.getLogger("utilidades")


@asynccontextmanager
async def lifespan(app):
    try:
        crear_indices()
    except Exception as error:
        log.warning("No se pudo conectar con MongoDB al arrancar: %s", error)
    avisar_si_falta_usuario()
    yield


app = FastAPI(
    title="API de Utilidades, Estadísticas y Soporte",
    description="Microservicio de Utilidades de Subsonic Festival.",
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


@app.exception_handler(ErrorApi)
async def manejar_error_api(request: Request, error: ErrorApi):
    return JSONResponse(status_code=error.estado, content={"mensaje": error.mensaje})


@app.exception_handler(PyMongoError)
async def manejar_mongo(request: Request, error: PyMongoError):
    log.error("Error de MongoDB: %s", error)
    return JSONResponse(status_code=503, content={"mensaje": "La base de datos MongoDB no está disponible"})


@app.exception_handler(RequestValidationError)
async def manejar_validacion(request: Request, error: RequestValidationError):
    detalles = "; ".join(f"{'.'.join(str(p) for p in e['loc'][1:]) or 'cuerpo'}: {e['msg']}" for e in error.errors())
    return JSONResponse(status_code=400, content={"mensaje": f"Datos de entrada incorrectos ({detalles})"})


app.include_router(estadistica_controller.router, prefix="/api")
app.include_router(soporte_controller.router, prefix="/api")

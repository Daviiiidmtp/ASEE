import connexion
from connexion.middleware import MiddlewarePosition
from starlette.middleware.cors import CORSMiddleware

from openapi_server import config
from openapi_server.controllers._errores_http import registrar_manejadores


def crear_app(validar_respuestas=False):
    """Monta la API a partir de openapi/openapi.yaml (rutas, validación y /api/ui).

    validar_respuestas=True comprueba además cada respuesta contra el yaml (se usa en los tests).
    """
    app = connexion.App(__name__, specification_dir="./openapi/")
    app.add_api(
        "openapi.yaml",
        arguments={"title": "API de Gestión de Artistas"},
        pythonic_params=True,
        validate_responses=validar_respuestas,
    )
    registrar_manejadores(app)
    # Permite que el frontend (otro origen, p. ej. http://localhost:5173) llame a la API.
    app.add_middleware(
        CORSMiddleware,
        position=MiddlewarePosition.BEFORE_EXCEPTION,
        allow_origins=config.cors_origins(),
        allow_methods=["*"],
        allow_headers=["*"],
    )
    return app

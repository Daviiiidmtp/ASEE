#!/usr/bin/env python3
import os
from pathlib import Path

from dotenv import load_dotenv

# Carga la configuración de ARTISTA_MICRO_SERVICE/.env antes de importar el resto,
# porque algunos módulos leen las variables al importarse.
load_dotenv(Path(__file__).resolve().parents[1] / ".env")

from openapi_server.app import crear_app  # noqa: E402
from openapi_server.database import crear_tablas  # noqa: E402
from openapi_server.security.auth import warn_if_auth_not_configured  # noqa: E402


def main():
    crear_tablas()
    app = crear_app()

    warn_if_auth_not_configured()
    # Por defecto solo acepta conexiones desde esta misma máquina (127.0.0.1).
    # Para aceptarlas desde fuera (otra máquina o un contenedor sin red host),
    # pon HOST=0.0.0.0 en el .env.
    app.run(host=os.environ.get('HOST', '127.0.0.1'),
            port=int(os.environ.get('PORT', '8080')))


if __name__ == '__main__':
    main()

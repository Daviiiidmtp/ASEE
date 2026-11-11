#!/usr/bin/env python3
import os
from pathlib import Path

from dotenv import load_dotenv

# Carga la configuración de ARTISTA_MICRO_SERVICE/.env antes de importar el resto,
# porque algunos módulos leen las variables al importarse.
load_dotenv(Path(__file__).resolve().parents[1] / ".env")

import connexion  # noqa: E402

from openapi_server.controllers._helpers import warn_if_auth_not_configured  # noqa: E402


def main():
    app = connexion.App(__name__, specification_dir='./openapi/')
    app.add_api('openapi.yaml',
                arguments={'title': 'API de Gestión de Artistas'},
                pythonic_params=True)

    warn_if_auth_not_configured()
    # 0.0.0.0 es necesario dentro de Docker para que el puerto publicado
    # sea accesible desde fuera del contenedor.
    app.run(host=os.environ.get('HOST', '0.0.0.0'),
            port=int(os.environ.get('PORT', '8080')))


if __name__ == '__main__':
    main()

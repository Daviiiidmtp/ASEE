"""Configuración del microservicio (variables de entorno o archivo .env).

Se lee en cada llamada, no al importar, para que los tests puedan cambiarla.
"""
import os
from pathlib import Path

REMOTE_TIMEOUT = float(os.environ.get("REMOTE_TIMEOUT", "3"))


def ruta_base_datos():
    return Path(
        os.environ.get(
            "ARTISTAS_DATABASE",
            Path(__file__).resolve().parents[1] / "artistas.db",
        )
    )


def admin_token():
    return os.environ.get("ADMIN_TOKEN")


def url_servicio(variable):
    """USUARIO_URL, EVENTOS_URL o ESPACIOS_URL sin la barra final (None si no está)."""
    valor = os.environ.get(variable)
    return valor.rstrip("/") if valor else None

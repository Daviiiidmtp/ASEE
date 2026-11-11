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


def cors_origins():
    """Orígenes del navegador que pueden llamar a la API (CORS), separados por comas."""
    valor = os.environ.get("CORS_ORIGINS", "http://localhost:5173")
    return [origen.strip() for origen in valor.split(",") if origen.strip()]


def admin_token():
    return os.environ.get("ADMIN_TOKEN")


def url_servicio(variable):
    """USUARIO_URL, EVENTOS_URL o ESPACIOS_URL sin la barra final (None si no está)."""
    valor = os.environ.get(variable)
    return valor.rstrip("/") if valor else None

"""Configuración del microservicio (variables de entorno o archivo .env).

Se lee en cada llamada, no al importar, para que los tests puedan cambiarla.
"""
import os
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[1]  # carpeta ARTISTA_MICRO_SERVICE

REMOTE_TIMEOUT = float(os.environ.get("REMOTE_TIMEOUT", "3"))


def _ruta(valor):
    """Las rutas relativas del .env se toman respecto a la carpeta del servicio."""
    ruta = Path(valor)
    return ruta if ruta.is_absolute() else (RAIZ / ruta).resolve()


def ruta_base_datos():
    """Archivo SQLite: ARTISTAS_DATABASE, o artistas.db en la carpeta del servicio."""
    return _ruta(os.environ.get("ARTISTAS_DATABASE") or RAIZ / "artistas.db")


def database_url():
    """Vacía o sin definir: SQLite (artistas.db). Con valor: base de datos SQL externa."""
    return os.environ.get("ARTISTAS_DATABASE_URL") or f"sqlite:///{ruta_base_datos()}"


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

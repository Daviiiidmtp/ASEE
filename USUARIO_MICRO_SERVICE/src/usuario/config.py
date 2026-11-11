import os
from pathlib import Path

from dotenv import load_dotenv

RAIZ = Path(__file__).resolve().parents[2]
load_dotenv(RAIZ / ".env")


def _lista(nombre, defecto=""):
    return [v.strip().lower() for v in os.environ.get(nombre, defecto).split(",") if v.strip()]


def _bool(nombre):
    return os.environ.get(nombre, "0").strip().lower() in ("1", "true", "si", "yes")


# Vacía o sin definir: SQLite (usuarios.db). Con valor: base de datos SQL externa.
DATABASE_URL = os.environ.get("USUARIO_DATABASE_URL") or f"sqlite:///{RAIZ / 'usuarios.db'}"
def _ruta(valor):
    if valor and not Path(valor).is_absolute():
        return str((RAIZ / valor).resolve())
    return valor


FIREBASE_CREDENTIALS = _ruta(os.environ.get("FIREBASE_CREDENTIALS", ""))
AUTH_DEV = _bool("AUTH_DEV")
ADMIN_EMAILS = _lista("ADMIN_EMAILS")
CORS_ORIGINS = _lista("CORS_ORIGINS", "http://localhost:5173")
ESPACIOS_URL = os.environ.get("ESPACIOS_URL", "").rstrip("/")
TIMEOUT_REMOTO = float(os.environ.get("TIMEOUT_REMOTO", "3"))

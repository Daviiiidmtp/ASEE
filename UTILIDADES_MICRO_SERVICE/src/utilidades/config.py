import os
from pathlib import Path

from dotenv import load_dotenv

RAIZ = Path(__file__).resolve().parents[2]
load_dotenv(RAIZ / ".env")


def _url(nombre):
    return os.environ.get(nombre, "").strip().rstrip("/")


def _lista(nombre, defecto=""):
    return [v.strip() for v in os.environ.get(nombre, defecto).split(",") if v.strip()]


MONGO_URL = os.environ.get("MONGO_URL", "mongodb://localhost:27017")
MONGO_DB = os.environ.get("MONGO_DB", "utilidades")
USUARIO_URL = _url("USUARIO_URL")
EVENTOS_URL = _url("EVENTOS_URL")
ARTISTAS_URL = _url("ARTISTAS_URL")
ESPACIOS_URL = _url("ESPACIOS_URL")
ADMIN_TOKEN = os.environ.get("ADMIN_TOKEN", "").strip()
SERVICE_TOKEN = os.environ.get("SERVICE_TOKEN", "").strip() or ADMIN_TOKEN
REMOTE_TIMEOUT = float(os.environ.get("REMOTE_TIMEOUT", "3"))
CORS_ORIGINS = _lista("CORS_ORIGINS", "http://localhost:5173")
HOST = os.environ.get("HOST", "127.0.0.1")
PORT = int(os.environ.get("PORT", "8085"))

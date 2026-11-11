from contextlib import contextmanager

from sqlalchemy import create_engine, event
from sqlalchemy.orm import DeclarativeBase, Session
from sqlalchemy.pool import NullPool

from openapi_server import config


class Base(DeclarativeBase):
    pass


_engines = {}


def _activar_claves_foraneas(conexion, _registro):
    # SQLite no aplica ON DELETE CASCADE si no se activa en cada conexión.
    cursor = conexion.cursor()
    cursor.execute("PRAGMA foreign_keys = ON")
    cursor.close()


def es_sqlite(url):
    return url.startswith("sqlite")


def _crear_engine(url):
    if es_sqlite(url):
        # NullPool cierra la conexión al terminar cada sesión, así el archivo .db
        # no queda bloqueado (importante en Windows).
        engine = create_engine(url, poolclass=NullPool)
        event.listen(engine, "connect", _activar_claves_foraneas)
        return engine
    # Base de datos externa (MySQL, MariaDB, PostgreSQL...): se reutilizan las conexiones.
    # pool_pre_ping comprueba la conexión antes de usarla (MySQL cierra las inactivas).
    return create_engine(url, pool_pre_ping=True, pool_recycle=3600)


def get_engine():
    """Un engine por URL de base de datos (los tests usan una distinta en cada caso)."""
    url = config.database_url()
    engine = _engines.get(url)
    if engine is None:
        engine = _crear_engine(url)
        _engines[url] = engine
    return engine


def crear_tablas():
    from openapi_server.models import entities  # noqa: F401  (registra las tablas)

    if es_sqlite(config.database_url()):
        config.ruta_base_datos().parent.mkdir(parents=True, exist_ok=True)
    Base.metadata.create_all(get_engine())


@contextmanager
def sesion():
    """Abre una sesión de base de datos por petición y la cierra al terminar."""
    db = Session(get_engine(), expire_on_commit=False)
    try:
        yield db
    finally:
        db.close()

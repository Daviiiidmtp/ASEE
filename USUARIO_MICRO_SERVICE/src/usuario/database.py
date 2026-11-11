from sqlalchemy import create_engine
from sqlalchemy.orm import DeclarativeBase, sessionmaker

from usuario import config


class Base(DeclarativeBase):
    pass


if config.DATABASE_URL.startswith("sqlite"):
    engine = create_engine(config.DATABASE_URL, connect_args={"check_same_thread": False})
else:
    # Base de datos externa (MySQL, MariaDB, PostgreSQL...) definida en USUARIO_DATABASE_URL.
    # pool_pre_ping comprueba la conexión antes de usarla (MySQL cierra las inactivas).
    engine = create_engine(config.DATABASE_URL, pool_pre_ping=True, pool_recycle=3600)
SessionLocal = sessionmaker(bind=engine, autoflush=False, expire_on_commit=False)


def crear_tablas():
    from usuario.models import entities  # noqa: F401

    Base.metadata.create_all(engine)


def get_db():
    """Dependencia de FastAPI: abre una sesión de BD por petición y la cierra al terminar."""
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

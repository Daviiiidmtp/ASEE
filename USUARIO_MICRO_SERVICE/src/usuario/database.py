from sqlalchemy import create_engine
from sqlalchemy.orm import DeclarativeBase, sessionmaker

from usuario import config


class Base(DeclarativeBase):
    pass


_args = {"check_same_thread": False} if config.DATABASE_URL.startswith("sqlite") else {}
engine = create_engine(config.DATABASE_URL, connect_args=_args)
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

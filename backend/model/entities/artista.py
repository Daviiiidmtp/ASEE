from sqlalchemy import Column, Integer, String
from sqlalchemy.orm import Mapped,relationship
from model.entities.Base import Base

class Artista(Base):
    __tablename__ = 'artistas'

    id = Column(Integer, primary_key=True, autoincrement=True)
    nombre = Column(String(100), nullable=False, unique=True)

    # Relación inversa para ver todas las actuaciones (slots) de este artista
    slots: Mapped[list["Slot"]] = relationship(back_populates="artista", passive_deletes=True)
from sqlalchemy import Column, Integer, String, ForeignKey
from sqlalchemy.orm import Mapped,relationship
from model.entities.Base import Base

class Slot(Base):
    __tablename__ = 'slots'

    id = Column(Integer, primary_key=True, autoincrement=True)
    festival_id = Column(String(100), ForeignKey('festivales.id', ondelete='CASCADE'), nullable=False)
    artista_id = Column(Integer, ForeignKey('artistas.id', ondelete='CASCADE'), nullable=False)
    escenario = Column(String(100), nullable=False)
    horario = Column(String(50), nullable=False)

    festival: Mapped["Festivales"] = relationship(back_populates="slots")
    artista: Mapped["Artista"] = relationship(back_populates="slots")
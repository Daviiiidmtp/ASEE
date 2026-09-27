from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, UniqueConstraint, Float, Integer, Boolean, JSON
from sqlalchemy.orm import Mapped,declarative_base, relationship
from datetime import datetime, timezone
from model.entities.Base import Base

# TABLA FESTIVALES
class Festivales(Base):
    __tablename__ = 'festivales' # nombre de la tabla en la base de datos

    id = Column(String(100), primary_key=True) # usamos String porque los id son por ejemplo así: evento-belgium
    titulo = Column(String(200))
    pais = Column(String(100))
    ubicacion = Column(String(255))
    fechas = Column(String(100))
    desc = Column(Text) # Text permite textos más largos que String
    img = Column(String(255))
    
    # Guardamos las listas y diccionarios completos usando JSON
    tagsBusqueda = Column(JSON)
    precios = Column(JSON)
    servicios = Column(JSON)

    slots: Mapped[list["Slot"]] = relationship(back_populates="festival", cascade="all, delete-orphan")
    entradas: Mapped[list["Entradas"]] = relationship(back_populates="festival", cascade="all, delete-orphan")
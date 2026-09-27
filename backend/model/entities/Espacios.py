from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, UniqueConstraint, Float, Integer, Boolean, JSON
from sqlalchemy.orm import declarative_base, relationship
from datetime import datetime, timezone
from model.entities.Base import Base

# TABLA ESPACIOS
class Espacios(Base):
    __tablename__ = 'espacios'

    id = Column(Integer, primary_key=True, autoincrement=True)
    espacio_id = Column(String(50), unique=True, nullable=False)
    tipo = Column(String(100), nullable=False)
    tamaño = Column(String(100), nullable=True)
    ubicacion = Column(String(255), nullable=True)
    precio = Column(Float, nullable=False)
    disponibilidad = Column(Boolean, nullable=False, default=True)
    id_festival = Column(String(100), nullable=False)
    desc = Column(Text, nullable=True)
    dimensiones = Column(String(100), nullable=True)
    servicios = Column(Text, nullable=True)  # guarda lista como JSON o texto separado por comas

    alquileres = relationship("Alquileres", back_populates="espacio")


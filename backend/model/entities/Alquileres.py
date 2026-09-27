
from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, UniqueConstraint, Float, Integer, Boolean, JSON
from sqlalchemy.orm import declarative_base, relationship
from datetime import datetime, timezone
from model.entities.Base import Base

# TABLA ALQUILERES
class Alquileres(Base):
    __tablename__ = 'alquileres'

    id = Column(Integer, primary_key=True, autoincrement=True)
    espacio_id = Column(String(50), ForeignKey('espacios.espacio_id', ondelete='CASCADE'), nullable=False)
    proveedor_id = Column(String(100), ForeignKey('usuarios.email', ondelete='CASCADE'), nullable=False)
    evento_id = Column(String(100), nullable=False)
    fecha_ini = Column(DateTime, nullable=False)
    fecha_fin = Column(DateTime, nullable=False)
    comentarios = Column(Text, nullable=True)
    estado = Column(String(50), nullable=False, default='pendiente')

    espacio = relationship("Espacios", back_populates="alquileres")
    proveedor = relationship("Usuarios", back_populates="alquileres")
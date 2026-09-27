from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, UniqueConstraint, Float, Integer, Boolean, JSON
from sqlalchemy.orm import Mapped, declarative_base, relationship
from datetime import datetime, timezone
from model.entities.Base import Base

# TABLA USUARIOS
class Usuarios(Base):
    __tablename__ = 'usuarios' # nombre de la tabla en la base de datos

    id = Column(Integer, primary_key=True, autoincrement=True)
    nombre = Column(String(100))
    apellidos = Column(String(255))
    email = Column(String(255), unique=True)
    direccion = Column(String(100))
    telefono = Column(String(20))
    rol = Column(String(50), default='cliente') # 'usuario' o 'admin'
    activo = Column(Boolean, nullable=False, default=True)
    
    # campos exclusivos para proveedores
    tipo_servicio = Column(String(100), nullable=True) 
    descripcion_servicio = Column(Text, nullable=True)

    # relación con entradas
    entradas = relationship("Entradas", back_populates="comprador", passive_deletes=True)
    alquileres = relationship("Alquileres", back_populates="proveedor", passive_deletes=True)
    artistas_favoritos = relationship("ArtistasFavoritos", back_populates="usuario", passive_deletes=True)

    entradas: Mapped[list["Entradas"]] = relationship(back_populates="comprador", cascade="all, delete-orphan")
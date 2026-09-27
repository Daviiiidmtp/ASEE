from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, UniqueConstraint, Float, Integer, Boolean, JSON
from sqlalchemy.orm import declarative_base, relationship
from datetime import datetime, timezone
from model.entities.Base import Base

# TABLA PRODUCTOS
class Producto(Base):
    __tablename__ = "productos" # El nombre de la tabla en SQLite

    id_producto = Column(String, primary_key=True, index=True)
    nombre = Column(String, nullable=False)
    descripcion = Column(String)
    precio = Column(Float, nullable=False)
    imagen = Column(String)
    stock = Column(Integer, default=0)


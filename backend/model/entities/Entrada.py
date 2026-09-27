
from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, UniqueConstraint, Float, Integer, Boolean, JSON
from sqlalchemy.orm import Mapped,declarative_base, relationship
from datetime import datetime, timezone
from model.entities.Base import Base


# TABLA ENTRADAS
class Entradas(Base):
    __tablename__ = 'entradas'

    id = Column(Integer, primary_key=True, autoincrement=True)
    id_entrada = Column(String(50), unique=True)       # identificador legible, ej: "entrada-abc12345"
    id_festival = Column(String(100), ForeignKey('festivales.id', ondelete='CASCADE'), nullable=False)                  # id del festival, ej: "evento-belgium"
    evento = Column(String(255))                       # nombre del festival
    fecha = Column(String(100))                        # fechas en texto, ej: "18 – 27 Julio 2026"
    lugar = Column(String(255))                        # lugar del festival
    tipo = Column(String(50))                          # "Day Pass" o "Weekend Pass"
    precio = Column(Float)
    estado = Column(String(50), default='activa')      # 'activa', 'cancelada', 'cancelacion_solicitada'
    comprador_nombre = Column(String(255))
    comprador_email = Column(String(255), ForeignKey('usuarios.email', ondelete='CASCADE'), nullable=False)
    codigo_qr = Column(String(100))
    solicitud_cancelacion = Column(Boolean, default=False)
    motivo_cancelacion = Column(Text, nullable=True)

    # relación con usuarios
    comprador: Mapped["Usuarios"] = relationship(back_populates="entradas")
    festival: Mapped["Festivales"] = relationship(back_populates="entradas")

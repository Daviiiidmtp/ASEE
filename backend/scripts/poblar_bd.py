"""
Script para poblar la base de datos.
Ejecútalo desde la carpeta backend:

    cd backend
    python scripts/poblar_bd.py
"""

import sys
import os
from datetime import datetime
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from config.database import SessionLocal, engine
from model.entities.ArtistasFavoritos import ArtistasFavoritos
from model.entities.Alquileres import Alquileres
from model.entities.Espacios import Espacios
from model.entities.Producto import Producto
from model.entities.Entrada import Entradas
from model.entities.Festivales import Festivales
from model.entities.Usuarios import Usuarios
from model.entities.artista import Artista
from model.entities.Slot import Slot
from model.entities.Base import Base

# Crear todas las tablas si no existen
Base.metadata.create_all(bind=engine)

db = SessionLocal()

try:
    # ─────────────────────────────────────────────
    # USUARIOS 
    # ─────────────────────────────────────────────
    usuarios = [
        Usuarios(
            nombre="David",
            apellidos="García López",
            email="cliente@subsonic.com",
            direccion="Calle Mayor 10, Cáceres",
            telefono="+34 600 111 222",
            rol="cliente",
            activo=True,
        ),
        Usuarios(
            nombre="Ana",
            apellidos="Martínez Ruiz",
            email="proveedor@subsonic.com",
            direccion="Avenida de la Paz 5, Madrid",
            telefono="+34 600 333 444",
            rol="proveedor",
            activo=True,
            tipo_servicio="food-truck",
            descripcion_servicio="Puesto de comida y bebida artesanal para festivales.",
        ),
        Usuarios(
            nombre="Jose",
            apellidos="Nogales Sánchez",
            email="admin@subsonic.com",
            direccion="Plaza de España 1, Sevilla",
            telefono="+34 600 555 666",
            rol="admin",
            activo=True,
        ),
    ]

    for u in usuarios:
        existe = db.query(Usuarios).filter(Usuarios.email == u.email).first()
        if not existe:
            db.add(u)

    db.commit()
    print("[OK] Usuarios creados")

    # ─────────────────────────────────────────────
    # FESTIVALES (Sin horarios en JSON)
    # ─────────────────────────────────────────────
    festivales = [
        Festivales(
            id="evento-belgium",
            titulo="Subsonic Belgium",
            pais="Bélgica",
            ubicacion="Dreamville Grounds, Boom",
            fechas="18 – 27 Julio 2026",
            desc="La experiencia definitiva de música electrónica en los campos de Bélgica. Tres escenarios, más de 50 artistas internacionales y un ambiente único.",
            img="/subsonic_belgica.jpg",
            tagsBusqueda=["techno", "house", "trance", "belgium", "verano"],
            precios={"day": 89, "weekend": 199},
            servicios=[
                "Zona de acampada premium",
                "Food trucks internacionales",
                "Servicio médico 24h",
                "Transporte lanzadera",
                "Consigna de equipaje",
                "Zona de descanso",
            ]
        ),
        Festivales(
            id="evento-thailand",
            titulo="Subsonic Thailand",
            pais="Tailandia",
            ubicacion="Maya Festival Site, Pattaya",
            fechas="8 – 17 Agosto 2026",
            desc="Sumérgete en la vibrante escena electrónica tailandesa con vistas al mar y los mejores DJs del mundo.",
            img="/subsonic_tailandia.jpg",
            tagsBusqueda=["techno", "house", "asia", "verano", "playa"],
            precios={"day": 75, "weekend": 160},
            servicios=[
                "Zona VIP con piscina",
                "Restaurantes temáticos",
                "Servicio médico 24h",
                "Transporte desde Bangkok",
                "Zona de relax en la playa",
            ]
        ),
        Festivales(
            id="evento-brasil",
            titulo="Subsonic Brasil",
            pais="Brasil",
            ubicacion="Sambódromo, São Paulo",
            fechas="12 – 21 Septiembre 2026",
            desc="La energía de Brasil combinada con los mejores ritmos electrónicos del planeta. Una experiencia única en el corazón de São Paulo.",
            img="/subsonic_brasil.jpg",
            tagsBusqueda=["techno", "house", "brasil", "latinoamerica"],
            precios={"day": 65, "weekend": 140},
            servicios=[
                "Zona de samba interactiva",
                "Gastronomía brasileña",
                "Servicio médico 24h",
                "Traslados desde el aeropuerto",
                "Zona de acampada",
            ]
        ),
    ]

    for f in festivales:
        existe = db.query(Festivales).filter(Festivales.id == f.id).first()
        if not existe:
            db.add(f)

    db.commit()
    print("[OK] Festivales creados")

    # ─────────────────────────────────────────────
    # ARTISTAS Y SLOTS (NUEVO)
    # ─────────────────────────────────────────────
    nombres_artistas = [
        "Martin Garrix", "Tiësto", "David Guetta", "Armin van Buuren", 
        "Above & Beyond", "Hardwell", "Afrojack", "Steve Aoki", 
        "Skrillex", "Diplo", "Alok", "Anitta"
    ]
    
    artistas_db = {}
    for nombre in nombres_artistas:
        artista = db.query(Artista).filter(Artista.nombre == nombre).first()
        if not artista:
            artista = Artista(nombre=nombre)
            db.add(artista)
            db.flush() # Permite obtener el ID sin cerrar la transacción
        artistas_db[nombre] = artista
        
    db.commit()
    print("[OK] Artistas creados")

    slots = [
        # Subsonic Belgium
        Slot(festival_id="evento-belgium", artista_id=artistas_db["Martin Garrix"].id, escenario="Main Stage", horario="22:00 – 00:00"),
        Slot(festival_id="evento-belgium", artista_id=artistas_db["Tiësto"].id, escenario="Main Stage", horario="00:00 – 02:00"),
        Slot(festival_id="evento-belgium", artista_id=artistas_db["David Guetta"].id, escenario="Main Stage", horario="02:00 – 04:00"),
        Slot(festival_id="evento-belgium", artista_id=artistas_db["Armin van Buuren"].id, escenario="Trance Stage", horario="21:00 – 23:00"),
        Slot(festival_id="evento-belgium", artista_id=artistas_db["Above & Beyond"].id, escenario="Trance Stage", horario="23:00 – 01:00"),
        
        # Subsonic Thailand
        Slot(festival_id="evento-thailand", artista_id=artistas_db["Hardwell"].id, escenario="Ocean Stage", horario="21:00 – 23:00"),
        Slot(festival_id="evento-thailand", artista_id=artistas_db["Afrojack"].id, escenario="Ocean Stage", horario="23:00 – 01:00"),
        Slot(festival_id="evento-thailand", artista_id=artistas_db["Steve Aoki"].id, escenario="Ocean Stage", horario="01:00 – 03:00"),
        Slot(festival_id="evento-thailand", artista_id=artistas_db["Skrillex"].id, escenario="Jungle Stage", horario="22:00 – 00:00"),
        Slot(festival_id="evento-thailand", artista_id=artistas_db["Diplo"].id, escenario="Jungle Stage", horario="00:00 – 02:00"),

        # Subsonic Brasil
        Slot(festival_id="evento-brasil", artista_id=artistas_db["Alok"].id, escenario="Carnival Stage", horario="21:00 – 23:00"),
        Slot(festival_id="evento-brasil", artista_id=artistas_db["Anitta"].id, escenario="Carnival Stage", horario="23:00 – 01:00"),
        Slot(festival_id="evento-brasil", artista_id=artistas_db["David Guetta"].id, escenario="Carnival Stage", horario="01:00 – 03:00"),
    ]

    for s in slots:
        existe = db.query(Slot).filter(
            Slot.festival_id == s.festival_id,
            Slot.artista_id == s.artista_id,
            Slot.escenario == s.escenario
        ).first()
        if not existe:
            db.add(s)

    db.commit()
    print("[OK] Slots creados")

    # ─────────────────────────────────────────────
    # ENTRADAS 
    # ─────────────────────────────────────────────
    festival_belgium = db.query(Festivales).filter(Festivales.id == "evento-belgium").first()
    festival_thailand = db.query(Festivales).filter(Festivales.id == "evento-thailand").first()
    festival_brasil = db.query(Festivales).filter(Festivales.id == "evento-brasil").first()

    entradas = [
        Entradas(
            id_entrada="entrada-test-001",
            id_festival=festival_belgium.id if festival_belgium else "evento-belgium",
            evento=festival_belgium.titulo if festival_belgium else "Subsonic Belgium",
            fecha=festival_belgium.fechas if festival_belgium else "18 – 27 Julio 2026",
            lugar=festival_belgium.ubicacion if festival_belgium else "Dreamville Grounds, Boom",
            tipo="Weekend Pass",
            precio=199.0,
            estado="activa",
            comprador_nombre="David García López",
            comprador_email="cliente@subsonic.com",
            codigo_qr="QR-BE2026-001",
            solicitud_cancelacion=False,
        ),
        Entradas(
            id_entrada="entrada-test-002",
            id_festival=festival_thailand.id if festival_thailand else "evento-thailand",
            evento=festival_thailand.titulo if festival_thailand else "Subsonic Thailand",
            fecha=festival_thailand.fechas if festival_thailand else "8 – 17 Agosto 2026",
            lugar=festival_thailand.ubicacion if festival_thailand else "Maya Festival Site, Pattaya",
            tipo="Day Pass",
            precio=75.0,
            estado="activa",
            comprador_nombre="David García López",
            comprador_email="cliente@subsonic.com",
            codigo_qr="QR-TH2026-001",
            solicitud_cancelacion=False,
        ),
        Entradas(
            id_entrada="entrada-test-003",
            id_festival=festival_brasil.id if festival_brasil else "evento-brasil",
            evento=festival_brasil.titulo if festival_brasil else "Subsonic Brasil",
            fecha=festival_brasil.fechas if festival_brasil else "12 – 21 Septiembre 2026",
            lugar=festival_brasil.ubicacion if festival_brasil else "Sambódromo, São Paulo",
            tipo="Day Pass",
            precio=65.0,
            estado="cancelada",
            comprador_nombre="David García López",
            comprador_email="cliente@subsonic.com",
            codigo_qr="QR-BR2026-001",
            solicitud_cancelacion=True,
            motivo_cancelacion="Cancelación solicitada por el usuario",
        ),
    ]

    for e in entradas:
        existe = db.query(Entradas).filter(Entradas.id_entrada == e.id_entrada).first()
        if not existe:
            db.add(e)

    db.commit()
    print("[OK] Entradas creadas")

    # ─────────────────────────────────────────────
    # PRODUCTOS 
    # ─────────────────────────────────────────────
    productos = [
        Producto(id_producto="M001", nombre="Camiseta Oficial", descripcion="Tallas: XS/ S / M / L / XL", precio=29.99, imagen="camiseta.jpg", stock=150),
        Producto(id_producto="M002", nombre="Gorra Black", descripcion="Talla Única Ajustable", precio=19.99, imagen="gorra.jpg", stock=100),
        Producto(id_producto="M003", nombre="Sudadera Red", descripcion="Tallas: XS/ S / M / L / XL", precio=49.99, imagen="sudadera.jpg", stock=0),
    ]

    for p in productos:
        existe = db.query(Producto).filter(Producto.id_producto == p.id_producto).first()
        if not existe:
            db.add(p)

    db.commit()
    print("[OK] Productos creados")

    # ─────────────────────────────────────────────
    # ESPACIOS (para proveedores)
    # ─────────────────────────────────────────────
    espacios = [
        Espacios(
            espacio_id="espacio-001",
            tipo="Food & Beverage",
            tamaño="Grande",
            ubicacion="Zona A - Entrada Principal",
            precio=1500.0,
            disponibilidad=True,
            id_festival="evento-belgium",
            desc="Espacio amplio para puesto de comida y bebida cerca de la entrada principal.",
            dimensiones="10x10m",
            servicios="Electricidad,Agua,Mostrador",
        ),
        Espacios(
            espacio_id="espacio-002",
            tipo="Merchandising",
            tamaño="Mediano",
            ubicacion="Zona B - Main Stage",
            precio=900.0,
            disponibilidad=True,
            id_festival="evento-belgium",
            desc="Espacio para venta de merchandising junto al escenario principal.",
            dimensiones="5x5m",
            servicios="Electricidad,Mostrador",
        ),
        Espacios(
            espacio_id="espacio-003",
            tipo="Food & Beverage",
            tamaño="Pequeño",
            ubicacion="Zona C - Camping",
            precio=600.0,
            disponibilidad=False,
            id_festival="evento-thailand",
            desc="Puesto pequeño para servicio de bebidas en la zona de acampada.",
            dimensiones="3x3m",
            servicios="Electricidad",
        ),
    ]

    for esp in espacios:
        existe = db.query(Espacios).filter(Espacios.espacio_id == esp.espacio_id).first()
        if not existe:
            db.add(esp)

    db.commit()
    print("[OK] Espacios creados")

    # ─────────────────────────────────────────────
    # ALQUILERES (pruebas para proveedores)
    # ─────────────────────────────────────────────
    alquileres = [
        Alquileres(
            espacio_id="espacio-001",
            proveedor_id="proveedor@subsonic.com",
            evento_id="evento-belgium",
            fecha_ini=datetime(2026, 7, 18, 10, 0, 0),
            fecha_fin=datetime(2026, 7, 27, 23, 0, 0),
            comentarios="Puesto principal de comida artesana.",
            estado="aprobado",
        ),
        Alquileres(
            espacio_id="espacio-003",
            proveedor_id="proveedor@subsonic.com",
            evento_id="evento-thailand",
            fecha_ini=datetime(2026, 8, 8, 9, 0, 0),
            fecha_fin=datetime(2026, 8, 17, 22, 0, 0),
            comentarios="Solicitud para barra de bebidas en camping.",
            estado="pendiente",
        ),
    ]

    for alq in alquileres:
        existe = db.query(Alquileres).filter(
            Alquileres.espacio_id == alq.espacio_id,
            Alquileres.proveedor_id == alq.proveedor_id,
            Alquileres.evento_id == alq.evento_id,
        ).first()
        if not existe:
            db.add(alq)

    db.commit()
    print("[OK] Alquileres creados")

    # ─────────────────────────────────────────────
    # ARTISTAS FAVORITOS (cliente)
    # ─────────────────────────────────────────────
    artistas_favoritos = [
        ArtistasFavoritos(
            usuario_email="cliente@subsonic.com",
            nombre_artista="Diplo",
            id_festival="evento-thailand",
        ),
        ArtistasFavoritos(
            usuario_email="cliente@subsonic.com",
            nombre_artista="Tiësto",
            id_festival="evento-belgium",
        ),
        ArtistasFavoritos(
            usuario_email="cliente@subsonic.com",
            nombre_artista="Alok",
            id_festival="evento-brasil",
        ),
    ]

    for fav in artistas_favoritos:
        existe = db.query(ArtistasFavoritos).filter(
            ArtistasFavoritos.usuario_email == fav.usuario_email,
            ArtistasFavoritos.nombre_artista == fav.nombre_artista,
            ArtistasFavoritos.id_festival == fav.id_festival,
        ).first()
        if not existe:
            db.add(fav)

    db.commit()
    print("[OK] Artistas favoritos creados")

finally:
    db.close()

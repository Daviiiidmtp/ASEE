from config.database import SessionLocal
from model.entities.artista import Artista
from model.dto.artista_dto import ArtistaDTO

class ArtistaDAO:
    def obtener_por_id(self, id: int) -> ArtistaDTO | None:
        db = SessionLocal()
        try:
            artista = db.query(Artista).filter(Artista.id == id).first()
            if not artista:
                return None
            return ArtistaDTO(
                id=artista.id,
                nombre=artista.nombre
            )
        finally:
            db.close()

    def obtener_por_nombre(self, nombre: str) -> ArtistaDTO | None:
        db = SessionLocal()
        try:
            artista = db.query(Artista).filter(Artista.nombre.ilike(f"%{nombre}%")).first()
            if not artista:
                return None
            return ArtistaDTO(
                id=artista.id,
                nombre=artista.nombre
            )
        finally:
            db.close()

    def crear(self, artista_dto: ArtistaDTO) -> ArtistaDTO:
        db = SessionLocal()
        try:
            nuevo_artista = Artista(nombre=artista_dto.nombre)
            db.add(nuevo_artista)
            db.commit()
            db.refresh(nuevo_artista)
            
            return ArtistaDTO(
                id=nuevo_artista.id,
                nombre=nuevo_artista.nombre
            )
        finally:
            db.close()

    def obtener_todos(self) -> list[ArtistaDTO]:
        db = SessionLocal()
        try:
            artistas_db = db.query(Artista).all()
            return [ArtistaDTO(id=a.id, nombre=a.nombre) for a in artistas_db]
        finally:
            db.close()
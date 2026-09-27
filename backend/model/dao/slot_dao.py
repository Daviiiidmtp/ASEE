from config.database import SessionLocal
from model.entities.Slot import Slot
from model.dto.slot_dto import SlotDTO

class SlotDAO:
    def crear(self, slot_dto: SlotDTO) -> SlotDTO:
        db = SessionLocal()
        try:
            nuevo_slot = Slot(
                festival_id=slot_dto.festival_id,
                artista_id=slot_dto.artista_id,
                escenario=slot_dto.escenario,
                horario=slot_dto.horario
            )
            db.add(nuevo_slot)
            db.commit()
            db.refresh(nuevo_slot)
            
            # Retornamos el DTO construido con los datos ya persistidos
            return SlotDTO(
                id=nuevo_slot.id,
                festival_id=nuevo_slot.festival_id,
                artista_id=nuevo_slot.artista_id,
                escenario=nuevo_slot.escenario,
                horario=nuevo_slot.horario
            )
        finally:
            db.close()

    def eliminar_por_festival(self, festival_id: str) -> bool:
        db = SessionLocal()
        try:
            db.query(Slot).filter(Slot.festival_id == festival_id).delete()
            db.commit()
            return True
        finally:
            db.close()
            
    def obtener_por_festival(self, festival_id: str) -> list[SlotDTO]:
        db = SessionLocal()
        try:
            slots_db = db.query(Slot).filter(Slot.festival_id == festival_id).all()
            return [
                SlotDTO(
                    id=s.id,
                    festival_id=s.festival_id,
                    artista_id=s.artista_id,
                    escenario=s.escenario,
                    horario=s.horario
                )
                for s in slots_db
            ]
        finally:
            db.close()
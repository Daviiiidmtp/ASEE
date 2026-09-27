from model.entities.Slot import Slot

class SlotDAO:
    def obtener_por_festival(self, db, festival_id: str):
        # Devuelve todos los slots de un festival específico
        return db.query(Slot).filter(Slot.festival_id == festival_id).all()
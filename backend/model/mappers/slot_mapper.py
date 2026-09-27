class SlotMapper:
    @staticmethod
    def to_dto(slot_db):
        return {
            "id": slot_db.id,
            "stage": slot_db.escenario,
            "horario": slot_db.horario,
            "artista": slot_db.artista.nombre # Accedemos a la relación para sacar el nombre
        }
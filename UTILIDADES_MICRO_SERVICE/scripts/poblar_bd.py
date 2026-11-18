import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "src"))

from utilidades.database import crear_indices, obtener_db
from utilidades.repositories import soporte_repository

CONSULTAS = [
    ({"id": "1", "nombre": "Ana", "apellidos": "López", "email": "cliente@subsonic.com", "rol": "cliente", "activo": True},
     "pendiente", "No me ha llegado el correo con la entrada.", "tecnico"),
    ({"id": "2", "nombre": "Pepe", "apellidos": "Ruiz", "email": "proveedor@subsonic.com", "rol": "proveedor", "activo": True},
     "en_proceso", "¿Cuándo se confirma mi alquiler del espacio?", "soporte_operativo"),
    ({"id": "1", "nombre": "Ana", "apellidos": "López", "email": "cliente@subsonic.com", "rol": "cliente", "activo": True},
     "resuelta", "Me han cobrado dos veces el pase VIP.", "pago"),
]

if __name__ == "__main__":
    db = obtener_db()
    db.soporte.delete_many({})
    db.estadisticas.delete_many({})
    db.contadores.delete_many({})
    crear_indices()
    for usuario, estado, mensaje, categoria in CONSULTAS:
        soporte_repository.crear(usuario, estado, mensaje, categoria)
    print(f"Insertadas {len(CONSULTAS)} consultas de soporte en '{db.name}'.")

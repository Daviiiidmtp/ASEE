from pymongo import MongoClient, ReturnDocument

from utilidades import config

_cliente = None
_db = None


def obtener_db():
    global _cliente, _db
    if _db is None:
        _cliente = MongoClient(config.MONGO_URL, serverSelectionTimeoutMS=3000, tz_aware=True)
        _db = _cliente[config.MONGO_DB]
    return _db


def usar_db(db):
    global _db
    _db = db


def siguiente_id(nombre):
    contador = obtener_db().contadores.find_one_and_update(
        {"_id": nombre},
        {"$inc": {"valor": 1}},
        upsert=True,
        return_document=ReturnDocument.AFTER,
    )
    return contador["valor"]


def crear_indices():
    db = obtener_db()
    db.soporte.create_index("id_consulta", unique=True)
    db.soporte.create_index("usuario.email")

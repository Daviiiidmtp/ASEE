import re
from datetime import datetime, timezone

from utilidades.database import obtener_db, siguiente_id

CAMPOS = ("id_consulta", "usuario", "estado_consulta", "mensaje", "categoria_contacto")


def _limpiar(documento):
    return {campo: documento[campo] for campo in CAMPOS} if documento else None


def crear(usuario, estado, mensaje, categoria):
    ahora = datetime.now(timezone.utc)
    documento = {
        "id_consulta": siguiente_id("soporte"),
        "usuario": usuario,
        "estado_consulta": estado,
        "mensaje": mensaje,
        "categoria_contacto": categoria,
        "creada": ahora,
        "actualizada": ahora,
    }
    obtener_db().soporte.insert_one(documento)
    return _limpiar(documento)


def listar(email=None):
    # Sin distinguir mayúsculas, por si hay consultas antiguas guardadas con el email tal cual
    filtro = {"usuario.email": {"$regex": f"^{re.escape(email)}$", "$options": "i"}} if email else {}
    return [_limpiar(d) for d in obtener_db().soporte.find(filtro).sort("id_consulta", 1)]


def buscar(id_consulta):
    return _limpiar(obtener_db().soporte.find_one({"id_consulta": id_consulta}))


def actualizar(id_consulta, cambios):
    cambios = {**cambios, "actualizada": datetime.now(timezone.utc)}
    obtener_db().soporte.update_one({"id_consulta": id_consulta}, {"$set": cambios})
    return buscar(id_consulta)

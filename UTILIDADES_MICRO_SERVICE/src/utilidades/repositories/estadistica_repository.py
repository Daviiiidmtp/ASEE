from datetime import datetime, timezone

from utilidades.database import obtener_db

CAMPOS = ("metrica", "evento_correspondiente", "volumen_de_visitas", "volumen_de_ventas_e_ingresos")


def guardar(id_estadistica, datos):
    documento = {campo: datos[campo] for campo in CAMPOS}
    documento["actualizada"] = datetime.now(timezone.utc)
    obtener_db().estadisticas.replace_one({"_id": id_estadistica}, documento, upsert=True)


def buscar(id_estadistica):
    documento = obtener_db().estadisticas.find_one({"_id": id_estadistica})
    if documento is None:
        return None
    return {campo: documento[campo] for campo in CAMPOS}

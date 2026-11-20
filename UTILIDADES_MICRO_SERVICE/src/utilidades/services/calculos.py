from decimal import ROUND_HALF_UP, Decimal

CANCELADA = "cancelada"


def entradas_validas(entradas):
    return [e for e in entradas if e.get("estado") != CANCELADA]


def ingresos(entradas):
    total = sum((Decimal(str(e.get("precio") or 0)) for e in entradas), Decimal(0))
    return int(total.quantize(Decimal("1"), rounding=ROUND_HALF_UP))


def agrupar_por_festival(festivales, entradas):
    validas = entradas_validas(entradas)
    resultado = []
    for festival in festivales:
        id_festival = festival.get("id_festival")
        if id_festival is None:
            continue
        suyas = [e for e in validas if e.get("id_festival") == id_festival]
        resultado.append({
            "id_festival": id_festival,
            "evento_correspondiente": festival.get("nombre_evento") or f"Festival {id_festival}",
            "volumen_de_visitas": len(suyas),
            "volumen_de_ventas_e_ingresos": ingresos(suyas),
        })
    return resultado


def asistentes(festivales):
    """Suma de las entradas vendidas (no canceladas) que Eventos indica en cada festival."""
    return sum(int(f.get("entradas_vendidas") or 0) for f in festivales)


def contar_escenarios(horarios):
    return len({str(h.get("stage")).strip().lower() for h in horarios if h.get("stage")})


def proveedores_activos(proveedores):
    """Proveedores con la cuenta activa y algún alquiler activo, según GET /users/proveedores de Usuario."""
    return sum(1 for p in proveedores if p.get("estado") == "activo" and (p.get("alquileres_activos") or 0) > 0)

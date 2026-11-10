"""
Pobla la base de datos del microservicio de Usuario con un usuario de cada rol.

Ejecútalo desde la carpeta USUARIO_MICRO_SERVICE, con el entorno virtual activado:

    python scripts/poblar_bd.py

Usa la misma base de datos que el servicio (la de USUARIO_DATABASE_URL en el .env,
o usuarios.db por defecto). Se puede ejecutar varias veces: si un email ya existe,
no lo vuelve a crear.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "src"))

from usuario.database import SessionLocal, crear_tablas  # noqa: E402
from usuario.models.entities import UsuarioDB  # noqa: E402
from usuario.repositories.usuario_repository import UsuarioRepository  # noqa: E402

USUARIOS = [
    UsuarioDB(
        nombre="David",
        apellidos="García López",
        email="cliente@subsonic.com",
        direccion="Calle Mayor 10, Cáceres",
        telefono="+34 600 111 222",
        rol="cliente",
        activo=True,
    ),
    UsuarioDB(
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
    UsuarioDB(
        nombre="Jose",
        apellidos="Nogales Sánchez",
        email="admin@subsonic.com",
        direccion="Plaza de España 1, Sevilla",
        telefono="+34 600 555 666",
        rol="admin",
        activo=True,
    ),
]


def poblar():
    crear_tablas()
    with SessionLocal() as db:
        repositorio = UsuarioRepository(db)
        for usuario in USUARIOS:
            if repositorio.buscar_por_email(usuario.email):
                print(f"[--] {usuario.email} ya existe")
            else:
                repositorio.crear(usuario)
                print(f"[OK] {usuario.email} creado ({usuario.rol})")


if __name__ == "__main__":
    poblar()

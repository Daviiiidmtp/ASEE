from dataclasses import dataclass

import firebase_admin
from fastapi import Depends, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from firebase_admin import auth, credentials as fb_credentials

from usuario import config

bearer_auth = HTTPBearer(auto_error=False, scheme_name="HTTPBearer")


@dataclass(frozen=True)
class Sesion:
    """Datos del usuario autenticado sacados del token de Firebase."""

    uid: str
    email: str
    nombre: str
    token: str


def _iniciar_firebase():
    if not firebase_admin._apps:
        if config.FIREBASE_CREDENTIALS:
            firebase_admin.initialize_app(fb_credentials.Certificate(config.FIREBASE_CREDENTIALS))
        else:
            firebase_admin.initialize_app()


def verificar_token(token):
    if config.AUTH_DEV:
        return {"uid": token, "email": token, "name": ""}
    _iniciar_firebase()
    return auth.verify_id_token(token)


def eliminar_usuario_firebase(uid):
    """Borra la cuenta en Firebase. En modo AUTH_DEV no hace nada."""
    if not uid or config.AUTH_DEV:
        return
    _iniciar_firebase()
    auth.delete_user(uid)


def _no_autorizado(detalle):
    return HTTPException(status_code=401, detail=detalle, headers={"WWW-Authenticate": "Bearer"})


async def get_sesion(
    credentials: HTTPAuthorizationCredentials = Depends(bearer_auth),
) -> Sesion:
    """Dependencia de FastAPI: valida el token Bearer y devuelve la sesión."""
    if credentials is None or credentials.scheme.lower() != "bearer":
        raise _no_autorizado("No se ha enviado un token Bearer")
    try:
        datos = verificar_token(credentials.credentials)
    except Exception:
        raise _no_autorizado("Token inválido o caducado")
    email = (datos.get("email") or "").strip().lower()
    if not email:
        raise _no_autorizado("El token no contiene un email")
    return Sesion(
        uid=datos.get("uid") or email,
        email=email,
        nombre=datos.get("name") or "",
        token=credentials.credentials,
    )

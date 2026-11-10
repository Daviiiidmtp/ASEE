from contextvars import ContextVar

import firebase_admin
from fastapi import Depends, HTTPException, Request
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from firebase_admin import auth, credentials as fb_credentials

from openapi_server import config
from openapi_server.models.extra_models import TokenModel

bearer_auth = HTTPBearer()
_sesion: ContextVar[dict] = ContextVar("sesion")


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


def sesion():
    return _sesion.get()


async def get_token_HTTPBearer(
    request: Request,
    credentials: HTTPAuthorizationCredentials = Depends(bearer_auth),
) -> TokenModel:
    try:
        datos = verificar_token(credentials.credentials)
    except Exception:
        raise HTTPException(status_code=401, detail="Token inválido o caducado")
    email = (datos.get("email") or "").strip().lower()
    if not email:
        raise HTTPException(status_code=401, detail="El token no contiene un email")
    _sesion.set({
        "uid": datos.get("uid"),
        "email": email,
        "nombre": datos.get("name") or "",
        "token": credentials.credentials,
        "request": request,
    })
    return TokenModel(sub=datos.get("uid") or email)

import { CanActivate, ExecutionContext, Injectable } from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { Request } from 'express';
import { UsuarioClient, UsuarioRemoto } from '../clients/usuario.client';
import { ErrorServicio } from '../services/error-servicio';

/** Roles que puede exigir una operación protegida. */
export type RolRequerido = 'admin' | 'cliente';

/** Nombre con el que @RequiereRol guarda el rol exigido en la ruta. */
export const ROL_REQUERIDO = 'rolRequerido';

const MENSAJE_ACCESO_DENEGADO: Record<RolRequerido, string> = {
  admin: 'Acceso denegado (Requiere permisos de Administrador)',
  cliente: 'Acceso denegado (Solo los clientes pueden realizar esta operación)',
};

/** Petición HTTP a la que el guard le añade el usuario identificado. */
export type PeticionAutenticada = Request & { usuario?: UsuarioRemoto };

/**
 * Se ejecuta antes que el controlador en las rutas marcadas con @RequiereRol.
 *
 * - 401 si falta el token Bearer o Usuario no lo reconoce.
 * - 403 si el usuario existe pero no tiene el rol que exige la operación.
 */
@Injectable()
export class AutenticacionGuard implements CanActivate {
  constructor(
    private readonly reflector: Reflector,
    private readonly usuarios: UsuarioClient,
  ) {}

  async canActivate(contexto: ExecutionContext): Promise<boolean> {
    const peticion = contexto.switchToHttp().getRequest<PeticionAutenticada>();
    const token = extraerToken(peticion.headers.authorization);
    const usuario = await this.usuarios.usuarioDelToken(token);

    const rol = this.reflector.getAllAndOverride<RolRequerido | undefined>(ROL_REQUERIDO, [
      contexto.getHandler(),
      contexto.getClass(),
    ]);
    if (rol && usuario.rol !== rol) {
      throw ErrorServicio.accesoDenegado(MENSAJE_ACCESO_DENEGADO[rol]);
    }

    peticion.usuario = usuario;
    return true;
  }
}

/** Saca el token de la cabecera "Authorization: Bearer <token>". */
function extraerToken(authorization: string | undefined): string {
  if (!authorization || !authorization.startsWith('Bearer ')) {
    throw ErrorServicio.noAutorizado();
  }
  const token = authorization.slice('Bearer '.length).trim();
  // Un token real solo lleva caracteres ASCII visibles; cualquier otra cosa no es un token.
  if (!/^[\x21-\x7E]+$/.test(token)) {
    throw ErrorServicio.noAutorizado();
  }
  return token;
}

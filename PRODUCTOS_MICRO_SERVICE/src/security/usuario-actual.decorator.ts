import { createParamDecorator, ExecutionContext } from '@nestjs/common';
import { UsuarioRemoto } from '../clients/usuario.client';
import { ErrorServicio } from '../services/error-servicio';
import { PeticionAutenticada } from './autenticacion.guard';

/**
 * Entrega al controlador el usuario que AutenticacionGuard ha identificado.
 *
 * Ejemplo: obtenerCarrito(@UsuarioActual() usuario: UsuarioRemoto)
 */
export const UsuarioActual = createParamDecorator((_dato: unknown, contexto: ExecutionContext): UsuarioRemoto => {
  const usuario = contexto.switchToHttp().getRequest<PeticionAutenticada>().usuario;
  if (!usuario) {
    // Solo pasaría si se usa en una ruta sin @RequiereRol.
    throw ErrorServicio.noAutorizado();
  }
  return usuario;
});

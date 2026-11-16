import { applyDecorators, SetMetadata, UseGuards } from '@nestjs/common';
import { AutenticacionGuard, ROL_REQUERIDO, RolRequerido } from './autenticacion.guard';

/**
 * Protege un controlador o una ruta: exige un token válido de un usuario con ese rol.
 *
 * Ejemplo: @RequiereRol('admin')
 */
export const RequiereRol = (rol: RolRequerido) =>
  applyDecorators(SetMetadata(ROL_REQUERIDO, rol), UseGuards(AutenticacionGuard));

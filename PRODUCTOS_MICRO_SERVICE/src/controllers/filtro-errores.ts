import { ArgumentsHost, Catch, ExceptionFilter, HttpException, Logger } from '@nestjs/common';
import { Response } from 'express';
import { Mensaje } from '../models/dto';
import { ErrorServicio } from '../services/error-servicio';

const MENSAJES: Record<number, string> = {
  400: 'Solicitud incorrecta',
  401: 'No autorizado',
  403: 'Acceso denegado',
  404: 'Recurso no encontrado',
  405: 'Método no permitido',
  500: 'Error interno del servidor',
};

/** Todos los errores salen como {"mensaje": "..."} con su código HTTP. */
@Catch()
export class FiltroErrores implements ExceptionFilter {
  private readonly logger = new Logger('Errores');

  catch(error: unknown, host: ArgumentsHost): void {
    const respuesta = host.switchToHttp().getResponse<Response>();
    const { estado, mensaje } = this.traducir(error);
    const cuerpo: Mensaje = { mensaje };
    respuesta.status(estado).json(cuerpo);
  }

  private traducir(error: unknown): { estado: number; mensaje: string } {
    // Errores de negocio lanzados por los servicios (p. ej. producto no encontrado).
    if (error instanceof ErrorServicio) {
      return { estado: error.estado, mensaje: error.message };
    }
    // Errores que detecta NestJS antes de llegar al controlador (ruta que no existe, JSON mal formado...).
    if (error instanceof HttpException) {
      const estado = error.getStatus();
      return { estado, mensaje: MENSAJES[estado] ?? 'Error' };
    }
    // Cualquier otra cosa es un fallo nuestro o de la base de datos: se registra y se responde 500.
    this.logger.error('Error no controlado', error instanceof Error ? error.stack : String(error));
    return { estado: 500, mensaje: MENSAJES[500] };
  }
}

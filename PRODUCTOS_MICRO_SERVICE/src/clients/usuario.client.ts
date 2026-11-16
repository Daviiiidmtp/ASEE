import { Injectable, Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { Configuracion } from '../config/configuracion';
import { ErrorServicio } from '../services/error-servicio';

/** Lo que Productos usa de la respuesta de GET /users. */
export interface UsuarioRemoto {
  id: string;
  nombre: string;
  email: string;
  rol: string;
}

/** Llamadas al microservicio de Usuario. */
@Injectable()
export class UsuarioClient {
  private readonly logger = new Logger('UsuarioClient');
  private readonly urlBase: string;
  private readonly timeoutMs: number;

  constructor(config: ConfigService<Configuracion, true>) {
    this.urlBase = config.get('usuarioUrl', { infer: true });
    this.timeoutMs = config.get('timeoutMs', { infer: true });
  }

  /**
   * GET /users con el token del cliente: Usuario valida el token y dice quién es y qué rol tiene.
   *
   * @throws ErrorServicio 401 si Usuario no reconoce el token, 403 si la cuenta está
   * desactivada y 500 si Usuario no responde o responde algo inesperado.
   */
  async usuarioDelToken(token: string): Promise<UsuarioRemoto> {
    let respuesta: Response;
    try {
      respuesta = await fetch(`${this.urlBase}/users`, {
        headers: { Authorization: `Bearer ${token}` },
        signal: AbortSignal.timeout(this.timeoutMs),
      });
    } catch (error) {
      throw this.noDisponible(`no responde (${error instanceof Error ? error.message : error})`);
    }

    if (respuesta.status === 401 || respuesta.status === 404) {
      throw ErrorServicio.noAutorizado();
    }
    if (respuesta.status === 403) {
      throw ErrorServicio.accesoDenegado('Acceso denegado');
    }
    if (respuesta.status !== 200) {
      throw this.noDisponible(`devolvió ${respuesta.status}`);
    }

    const perfil: unknown = await respuesta.json().catch(() => null);
    if (!esPerfil(perfil)) {
      throw this.noDisponible('devolvió un perfil no válido');
    }
    return {
      id: perfil.id,
      nombre: typeof perfil.nombre === 'string' ? perfil.nombre : '',
      email: typeof perfil.email === 'string' ? perfil.email : '',
      rol: perfil.rol,
    };
  }

  private noDisponible(motivo: string): ErrorServicio {
    this.logger.error(`El microservicio de Usuario (${this.urlBase}) ${motivo}`);
    return ErrorServicio.errorInterno();
  }
}

function esPerfil(valor: unknown): valor is { id: string; rol: string; nombre?: unknown; email?: unknown } {
  if (typeof valor !== 'object' || valor === null) {
    return false;
  }
  const perfil = valor as Record<string, unknown>;
  return typeof perfil.id === 'string' && typeof perfil.rol === 'string';
}

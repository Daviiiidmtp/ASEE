import { Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { createServer, IncomingMessage, Server, ServerResponse } from 'http';
import { AddressInfo } from 'net';
import { UsuarioClient } from '../src/clients/usuario.client';
import { Configuracion } from '../src/config/configuracion';

/**
 * Prueba el cliente real contra un microservicio de Usuario simulado: un servidor
 * HTTP local cuya respuesta depende del token que recibe.
 */
describe('UsuarioClient', () => {
  let usuarioSimulado: Server;
  let url: string;
  let ultimaCabecera: string | undefined;

  const PERFIL = { id: '2', nombre: 'David', apellidos: 'García', email: 'cliente@subsonic.com', rol: 'cliente' };

  const responder = (peticion: IncomingMessage, respuesta: ServerResponse): void => {
    ultimaCabecera = peticion.headers.authorization;
    const json = (estado: number, cuerpo: unknown): void => {
      respuesta.writeHead(estado, { 'Content-Type': 'application/json' });
      respuesta.end(JSON.stringify(cuerpo));
    };
    if (peticion.url !== '/api/users') {
      return json(404, { detail: 'Ruta desconocida' });
    }
    switch (ultimaCabecera) {
      case 'Bearer valido':
        return json(200, PERFIL);
      case 'Bearer sin-registrar':
        return json(404, { detail: 'Usuario no registrado' });
      case 'Bearer desactivado':
        return json(403, { detail: 'Cuenta desactivada' });
      case 'Bearer averia':
        return json(500, { detail: 'Error' });
      case 'Bearer perfil-raro':
        return json(200, { nombre: 'Sin id ni rol' });
      case 'Bearer lento':
        setTimeout(() => json(200, PERFIL), 1000);
        return;
      default:
        return json(401, { detail: 'Token inválido o caducado' });
    }
  };

  const cliente = (usuarioUrl = url): UsuarioClient => {
    const valores: Partial<Configuracion> = { usuarioUrl, timeoutMs: 300 };
    const config = { get: (clave: keyof Configuracion) => valores[clave] };
    return new UsuarioClient(config as unknown as ConfigService<Configuracion, true>);
  };

  beforeAll(async () => {
    Logger.overrideLogger(false); // El cliente registra los fallos de Usuario; aquí son esperados.
    usuarioSimulado = createServer(responder);
    await new Promise<void>((listo) => usuarioSimulado.listen(0, '127.0.0.1', listo));
    url = `http://127.0.0.1:${(usuarioSimulado.address() as AddressInfo).port}/api`;
  });

  afterAll(async () => {
    usuarioSimulado.closeAllConnections();
    await new Promise((cerrado) => usuarioSimulado.close(cerrado));
  });

  it('envía el token como Bearer a GET /users y devuelve id, nombre, email y rol', async () => {
    const usuario = await cliente().usuarioDelToken('valido');

    expect(ultimaCabecera).toBe('Bearer valido');
    expect(usuario).toEqual({ id: '2', nombre: 'David', email: 'cliente@subsonic.com', rol: 'cliente' });
  });

  it.each([
    ['Usuario no reconoce el token (401)', 'inventado', 401],
    ['el usuario no está registrado (404)', 'sin-registrar', 401],
    ['la cuenta está desactivada (403)', 'desactivado', 403],
    ['Usuario falla (500)', 'averia', 500],
    ['Usuario devuelve un perfil sin id ni rol', 'perfil-raro', 500],
    ['Usuario tarda más que el tiempo de espera', 'lento', 500],
  ])('si %s lanza un error con estado HTTP adecuado', async (_caso, token, estadoEsperado) => {
    await expect(cliente().usuarioDelToken(token)).rejects.toMatchObject({ estado: estadoEsperado });
  });

  it('si Usuario está apagado lanza un error 500', async () => {
    const clienteSinServidor = cliente('http://127.0.0.1:1/api');

    await expect(clienteSinServidor.usuarioDelToken('valido')).rejects.toMatchObject({ estado: 500 });
  });
});

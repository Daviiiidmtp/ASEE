import { INestApplication } from '@nestjs/common';
import { getConnectionToken } from '@nestjs/mongoose';
import { Test } from '@nestjs/testing';
import { MongoMemoryServer } from 'mongodb-memory-server';
import { Connection } from 'mongoose';
import { AppModule } from '../src/app.module';
import { UsuarioClient, UsuarioRemoto } from '../src/clients/usuario.client';
import { DatosIniciales } from '../src/datos/datos-iniciales';
import { ErrorServicio } from '../src/services/error-servicio';

/** Tokens que reconoce el Usuario simulado de las pruebas. Cualquier otro token no es válido. */
export const ADMIN = 'token-admin';
export const CLIENTE = 'token-cliente';
export const OTRO_CLIENTE = 'token-otro-cliente';

const USUARIOS: Record<string, UsuarioRemoto> = {
  [ADMIN]: { id: '1', nombre: 'Ana', email: 'admin@subsonic.com', rol: 'admin' },
  [CLIENTE]: { id: '2', nombre: 'David', email: 'cliente@subsonic.com', rol: 'cliente' },
  [OTRO_CLIENTE]: { id: '3', nombre: 'Lucía', email: 'lucia@subsonic.com', rol: 'cliente' },
};

export interface Respuesta {
  estado: number;
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  cuerpo: any;
}

interface OpcionesPeticion {
  token?: string;
  /** Se envía como JSON. */
  cuerpo?: unknown;
  /** Texto que se envía tal cual con Content-Type JSON (para probar JSON mal formado). */
  cuerpoEnBruto?: string;
}

/**
 * El microservicio completo para las pruebas: la aplicación real con un MongoDB
 * en memoria (no hace falta Docker) y el microservicio de Usuario simulado.
 */
export class ServicioDePrueba {
  private mongo: MongoMemoryServer;
  private app: INestApplication;
  private url: string;

  async arrancar(): Promise<void> {
    this.mongo = await MongoMemoryServer.create();
    process.env.PRODUCTOS_DATABASE_URL = this.mongo.getUri('productos_test');

    const modulo = await Test.createTestingModule({ imports: [AppModule] })
      .overrideProvider(UsuarioClient)
      .useValue({
        usuarioDelToken: async (token: string): Promise<UsuarioRemoto> => {
          const usuario = USUARIOS[token];
          if (!usuario) {
            throw ErrorServicio.noAutorizado();
          }
          return usuario;
        },
      })
      .compile();

    this.app = modulo.createNestApplication({ logger: false });
    this.app.setGlobalPrefix('api'); // Igual que en main.ts.
    await this.app.listen(0, '127.0.0.1'); // Puerto 0 = uno libre cualquiera.
    this.url = await this.app.getUrl();
  }

  async parar(): Promise<void> {
    await this.app?.close();
    await this.mongo?.stop();
  }

  /** Deja la base de datos como recién arrancada: solo los 3 productos de ejemplo. */
  async reiniciarDatos(): Promise<void> {
    for (const coleccion of Object.values(this.conexion().collections)) {
      await coleccion.deleteMany({});
    }
    await this.app.get(DatosIniciales).onApplicationBootstrap();
  }

  /** Documentos de una colección, para comprobar lo que se ha guardado en MongoDB. */
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  documentos(coleccion: string): Promise<any[]> {
    return this.conexion().collection(coleccion).find().toArray();
  }

  async peticion(metodo: string, ruta: string, opciones: OpcionesPeticion = {}): Promise<Respuesta> {
    const headers: Record<string, string> = {};
    if (opciones.token) {
      headers.Authorization = `Bearer ${opciones.token}`;
    }
    let body: string | undefined;
    if (opciones.cuerpoEnBruto !== undefined) {
      body = opciones.cuerpoEnBruto;
    } else if (opciones.cuerpo !== undefined) {
      body = JSON.stringify(opciones.cuerpo);
    }
    if (body !== undefined) {
      headers['Content-Type'] = 'application/json';
    }

    const respuesta = await fetch(`${this.url}/api${ruta}`, { method: metodo, headers, body });
    const texto = await respuesta.text();
    return { estado: respuesta.status, cuerpo: texto ? JSON.parse(texto) : null };
  }

  private conexion(): Connection {
    return this.app.get<Connection>(getConnectionToken());
  }
}

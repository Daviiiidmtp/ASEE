/**
 * Configuración del microservicio.
 *
 * Los valores salen del archivo .env (copia de .env.example) o de las variables
 * de entorno. Lo que no esté definido usa su valor por defecto.
 */
export interface Configuracion {
  /** Puerto en el que escucha la API. */
  puerto: number;
  /** Dirección en la que escucha la API. */
  host: string;
  /** URL de conexión a MongoDB. */
  mongoUrl: string;
  /** Orígenes del frontend que pueden llamar a la API desde el navegador (CORS). */
  corsOrigins: string[];
  /** URL base del microservicio de Usuario (con /api y sin barra final). */
  usuarioUrl: string;
  /** Milisegundos de espera en las llamadas a otros microservicios. */
  timeoutMs: number;
}

export function leerConfiguracion(): Configuracion {
  return {
    puerto: Number(process.env.PORT) || 8084,
    host: process.env.HOST || '127.0.0.1',
    mongoUrl: process.env.PRODUCTOS_DATABASE_URL || 'mongodb://127.0.0.1:27017/productos',
    corsOrigins: (process.env.CORS_ORIGINS || 'http://localhost:5173')
      .split(',')
      .map((origen) => origen.trim())
      .filter((origen) => origen.length > 0),
    usuarioUrl: (process.env.USUARIO_URL || 'http://127.0.0.1:8081/api').replace(/\/+$/, ''),
    timeoutMs: Number(process.env.REMOTE_TIMEOUT_MS) || 3000,
  };
}

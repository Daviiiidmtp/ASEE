import { Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module';
import { Configuracion } from './config/configuracion';

/** Punto de entrada: crea la aplicación y la pone a escuchar peticiones HTTP. */
async function arrancar(): Promise<void> {
  const app = await NestFactory.create(AppModule);
  const config = app.get<ConfigService<Configuracion, true>>(ConfigService);

  // Todas las rutas cuelgan de /api, como indica `servers` en la especificación OpenAPI.
  app.setGlobalPrefix('api');

  // Solo el frontend (CORS_ORIGINS) puede llamar a la API desde el navegador.
  app.enableCors({ origin: config.get('corsOrigins', { infer: true }) });

  const puerto = config.get('puerto', { infer: true });
  const host = config.get('host', { infer: true });
  await app.listen(puerto, host);
  new Logger('Productos').log(`API disponible en http://${host}:${puerto}/api`);
}

void arrancar();

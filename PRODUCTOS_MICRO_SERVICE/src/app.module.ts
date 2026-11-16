import { Logger, Module } from '@nestjs/common';
import { ConfigModule, ConfigService } from '@nestjs/config';
import { APP_FILTER } from '@nestjs/core';
import { MongooseModule } from '@nestjs/mongoose';
import { Connection } from 'mongoose';
import { UsuarioClient } from './clients/usuario.client';
import { Configuracion, leerConfiguracion } from './config/configuracion';
import { AdministracionController } from './controllers/administracion.controller';
import { CarritoController } from './controllers/carrito.controller';
import { ComprasController } from './controllers/compras.controller';
import { FiltroErrores } from './controllers/filtro-errores';
import { ProductosController } from './controllers/productos.controller';
import { DatosIniciales } from './datos/datos-iniciales';
import { CarritoDB, CarritoSchema } from './models/entities/carrito.entity';
import { CompraDB, CompraSchema } from './models/entities/compra.entity';
import { ProductoDB, ProductoSchema } from './models/entities/producto.entity';
import { CarritoRepository } from './repositories/carrito.repository';
import { CompraRepository } from './repositories/compra.repository';
import { ProductoRepository } from './repositories/producto.repository';
import { CarritoService } from './services/carrito.service';
import { CompraService } from './services/compra.service';
import { ProductoService } from './services/producto.service';

/** Módulo raíz: aquí se conecta todo lo que forma el microservicio. */
@Module({
  imports: [
    // Lee el archivo .env y deja la configuración disponible en toda la aplicación.
    ConfigModule.forRoot({ isGlobal: true, load: [leerConfiguracion] }),

    // Conexión a MongoDB. Si no responde, lo reintenta varias veces antes de rendirse.
    MongooseModule.forRootAsync({
      inject: [ConfigService],
      useFactory: (config: ConfigService<Configuracion, true>) => ({
        uri: config.get('mongoUrl', { infer: true }),
        serverSelectionTimeoutMS: 5000,
        connectionFactory: (conexion: Connection) => {
          new Logger('MongoDB').log(`Conectado a la base de datos "${conexion.name}"`);
          return conexion;
        },
      }),
    }),

    // Colecciones de MongoDB que usa el servicio.
    MongooseModule.forFeature([
      { name: ProductoDB.name, schema: ProductoSchema },
      { name: CarritoDB.name, schema: CarritoSchema },
      { name: CompraDB.name, schema: CompraSchema },
    ]),
  ],
  // Flujo de una petición: controller -> service -> repository -> MongoDB.
  controllers: [ProductosController, AdministracionController, CarritoController, ComprasController],
  providers: [
    ProductoService,
    ProductoRepository,
    CarritoService,
    CarritoRepository,
    CompraService,
    CompraRepository,
    UsuarioClient,
    DatosIniciales,
    // Convierte cualquier error en {"mensaje": "..."}.
    { provide: APP_FILTER, useClass: FiltroErrores },
  ],
})
export class AppModule {}

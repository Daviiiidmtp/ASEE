import { DynamicModule, Module, Provider } from '@nestjs/common';
import { ApiImplementations } from './api-implementations'
import { AdministracinApi } from './api';
import { AdministracinApiController } from './controllers';
import { CarritoApi } from './api';
import { CarritoApiController } from './controllers';
import { ComprasApi } from './api';
import { ComprasApiController } from './controllers';
import { ProductosApi } from './api';
import { ProductosApiController } from './controllers';

export type ApiModuleConfiguration = {
  /**
  * your Api implementations
  */
  apiImplementations: ApiImplementations,
  /**
  * additional Providers that may be used by your implementations
  */
  providers?: Provider[],
}

@Module({})
export class ApiModule {
  static forRoot(configuration: ApiModuleConfiguration): DynamicModule {
      const providers: Provider[] = [
        {
          provide: AdministracinApi,
          useClass: configuration.apiImplementations.administracinApi
        },
        {
          provide: CarritoApi,
          useClass: configuration.apiImplementations.carritoApi
        },
        {
          provide: ComprasApi,
          useClass: configuration.apiImplementations.comprasApi
        },
        {
          provide: ProductosApi,
          useClass: configuration.apiImplementations.productosApi
        },
        ...(configuration.providers || []),
      ];

      return {
        module: ApiModule,
        controllers: [
          AdministracinApiController,
          CarritoApiController,
          ComprasApiController,
          ProductosApiController,
        ],
        providers: [...providers],
        exports: [...providers]
      }
    }
}
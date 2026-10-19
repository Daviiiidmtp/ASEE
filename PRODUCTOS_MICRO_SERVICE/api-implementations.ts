import { Type } from '@nestjs/common';
import { AdministracinApi } from './api';
import { CarritoApi } from './api';
import { ComprasApi } from './api';
import { ProductosApi } from './api';

/**
 * Provide this type to {@link ApiModule} to provide your API implementations
**/
export type ApiImplementations = {
  administracinApi: Type<AdministracinApi>
  carritoApi: Type<CarritoApi>
  comprasApi: Type<ComprasApi>
  productosApi: Type<ProductosApi>
};

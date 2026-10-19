import { Body, Controller, DefaultValuePipe, Get, Param, ParseIntPipe, ParseFloatPipe, Query, Req } from '@nestjs/common';
import { Observable } from 'rxjs';
import { Cookies, Headers } from '../decorators';
import { ProductosApi } from '../api';
import { CatalogoResponse, Producto,  } from '../models';

@Controller()
export class ProductosApiController {
  constructor(private readonly productosApi: ProductosApi) {}

  @Get('/productos')
  listarProductos(@Req() request: Request): Array<Producto> | Promise<Array<Producto>> | Observable<Array<Producto>> {
    return this.productosApi.listarProductos(request);
  }

  @Get('/productos/:id_producto')
  obtenerProducto(@Param('id_producto') idProducto: string, @Req() request: Request): Producto | Promise<Producto> | Observable<Producto> {
    return this.productosApi.obtenerProducto(idProducto, request);
  }

  @Get('/merchandising')
  obtenerProductos(@Req() request: Request): CatalogoResponse | Promise<CatalogoResponse> | Observable<CatalogoResponse> {
    return this.productosApi.obtenerProductos(request);
  }

} 
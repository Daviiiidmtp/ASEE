import { Body, Controller, DefaultValuePipe, Delete, Post, Put, Param, ParseIntPipe, ParseFloatPipe, Query, Req } from '@nestjs/common';
import { Observable } from 'rxjs';
import { Cookies, Headers } from '../decorators';
import { AdministracinApi } from '../api';
import { Producto, ProductoRequest,  } from '../models';

@Controller()
export class AdministracinApiController {
  constructor(private readonly administracinApi: AdministracinApi) {}

  @Put('/productos/:id_producto')
  actualizarProducto(@Param('id_producto') idProducto: string, @Body() productoRequest: ProductoRequest, @Req() request: Request): Producto | Promise<Producto> | Observable<Producto> {
    return this.administracinApi.actualizarProducto(idProducto, productoRequest, request);
  }

  @Post('/productos')
  crearProducto(@Body() productoRequest: ProductoRequest, @Req() request: Request): Producto | Promise<Producto> | Observable<Producto> {
    return this.administracinApi.crearProducto(productoRequest, request);
  }

  @Delete('/productos/:id_producto')
  eliminarProducto(@Param('id_producto') idProducto: string, @Req() request: Request): void | Promise<void> | Observable<void> {
    return this.administracinApi.eliminarProducto(idProducto, request);
  }

} 
import { Body, Controller, DefaultValuePipe, Delete, Get, Post, Put, Param, ParseIntPipe, ParseFloatPipe, Query, Req } from '@nestjs/common';
import { Observable } from 'rxjs';
import { Cookies, Headers } from '../decorators';
import { CarritoApi } from '../api';
import { ActualizarCantidadCarritoRequest, CarritoItemRequest, CarritoResponse,  } from '../models';

@Controller()
export class CarritoApiController {
  constructor(private readonly carritoApi: CarritoApi) {}

  @Post('/carrito/items')
  aadirProductoCarrito(@Body() carritoItemRequest: CarritoItemRequest, @Req() request: Request): CarritoResponse | Promise<CarritoResponse> | Observable<CarritoResponse> {
    return this.carritoApi.aadirProductoCarrito(carritoItemRequest, request);
  }

  @Put('/carrito/items/:id_producto')
  actualizarCantidadCarrito(@Param('id_producto') idProducto: string, @Body() actualizarCantidadCarritoRequest: ActualizarCantidadCarritoRequest, @Req() request: Request): CarritoResponse | Promise<CarritoResponse> | Observable<CarritoResponse> {
    return this.carritoApi.actualizarCantidadCarrito(idProducto, actualizarCantidadCarritoRequest, request);
  }

  @Delete('/carrito/items/:id_producto')
  eliminarProductoCarrito(@Param('id_producto') idProducto: string, @Req() request: Request): CarritoResponse | Promise<CarritoResponse> | Observable<CarritoResponse> {
    return this.carritoApi.eliminarProductoCarrito(idProducto, request);
  }

  @Get('/carrito')
  obtenerCarrito(@Req() request: Request): CarritoResponse | Promise<CarritoResponse> | Observable<CarritoResponse> {
    return this.carritoApi.obtenerCarrito(request);
  }

} 
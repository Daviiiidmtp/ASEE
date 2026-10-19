import { Injectable } from '@nestjs/common';
import { Observable } from 'rxjs';
import { ActualizarCantidadCarritoRequest, CarritoItemRequest, CarritoResponse,  } from '../models';


@Injectable()
export abstract class CarritoApi {

  abstract aadirProductoCarrito(carritoItemRequest: CarritoItemRequest,  request: Request): CarritoResponse | Promise<CarritoResponse> | Observable<CarritoResponse>;


  abstract actualizarCantidadCarrito(idProducto: string, actualizarCantidadCarritoRequest: ActualizarCantidadCarritoRequest,  request: Request): CarritoResponse | Promise<CarritoResponse> | Observable<CarritoResponse>;


  abstract eliminarProductoCarrito(idProducto: string,  request: Request): CarritoResponse | Promise<CarritoResponse> | Observable<CarritoResponse>;


  abstract obtenerCarrito( request: Request): CarritoResponse | Promise<CarritoResponse> | Observable<CarritoResponse>;

} 
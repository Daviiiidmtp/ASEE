import { Injectable } from '@nestjs/common';
import { Observable } from 'rxjs';
import { Producto, ProductoRequest,  } from '../models';


@Injectable()
export abstract class AdministracinApi {

  abstract actualizarProducto(idProducto: string, productoRequest: ProductoRequest,  request: Request): Producto | Promise<Producto> | Observable<Producto>;


  abstract crearProducto(productoRequest: ProductoRequest,  request: Request): Producto | Promise<Producto> | Observable<Producto>;


  abstract eliminarProducto(idProducto: string,  request: Request): void | Promise<void> | Observable<void>;

} 
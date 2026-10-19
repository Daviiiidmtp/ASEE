import { Injectable } from '@nestjs/common';
import { Observable } from 'rxjs';
import { CatalogoResponse, Producto,  } from '../models';


@Injectable()
export abstract class ProductosApi {

  abstract listarProductos( request: Request): Array<Producto> | Promise<Array<Producto>> | Observable<Array<Producto>>;


  abstract obtenerProducto(idProducto: string,  request: Request): Producto | Promise<Producto> | Observable<Producto>;


  abstract obtenerProductos( request: Request): CatalogoResponse | Promise<CatalogoResponse> | Observable<CatalogoResponse>;

} 
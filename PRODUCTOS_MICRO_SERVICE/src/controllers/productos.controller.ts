import { Controller, Get, Param } from '@nestjs/common';
import { CatalogoResponse, Producto } from '../models/dto';
import { ProductoService } from '../services/producto.service';

/** Catálogo público (etiqueta "Productos" de la especificación). No requiere token. */
@Controller()
export class ProductosController {
  constructor(private readonly productos: ProductoService) {}

  @Get('productos')
  listarProductos(): Promise<Producto[]> {
    return this.productos.listar();
  }

  @Get('productos/:id_producto')
  obtenerProducto(@Param('id_producto') idProducto: string): Promise<Producto> {
    return this.productos.obtener(idProducto);
  }

  @Get('merchandising')
  obtenerCatalogoTienda(): Promise<CatalogoResponse> {
    return this.productos.catalogo();
  }
}

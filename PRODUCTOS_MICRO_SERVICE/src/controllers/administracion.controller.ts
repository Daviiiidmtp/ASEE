import { Body, Controller, Delete, Param, Post, Put } from '@nestjs/common';
import { Producto } from '../models/dto';
import { RequiereRol } from '../security/requiere-rol.decorator';
import { ProductoService } from '../services/producto.service';

/** Gestión del catálogo (etiqueta "Administración" de la especificación). Solo administradores. */
@Controller('productos')
@RequiereRol('admin')
export class AdministracionController {
  constructor(private readonly productos: ProductoService) {}

  @Post()
  crearProducto(@Body() cuerpo: unknown): Promise<Producto> {
    return this.productos.crear(cuerpo);
  }

  @Put(':id_producto')
  actualizarProducto(@Param('id_producto') idProducto: string, @Body() cuerpo: unknown): Promise<Producto> {
    return this.productos.actualizar(idProducto, cuerpo);
  }

  @Delete(':id_producto')
  async eliminarProducto(@Param('id_producto') idProducto: string): Promise<{ mensaje: string }> {
    await this.productos.eliminar(idProducto);
    return { mensaje: 'Producto eliminado correctamente' };
  }
}

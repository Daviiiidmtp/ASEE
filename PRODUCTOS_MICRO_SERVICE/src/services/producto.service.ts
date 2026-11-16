import { Injectable } from '@nestjs/common';
import { CatalogoResponse, Producto } from '../models/dto';
import { CarritoRepository } from '../repositories/carrito.repository';
import { ProductoRepository } from '../repositories/producto.repository';
import { ErrorServicio } from './error-servicio';
import { aProducto } from './mappers';
import { validarProductoRequest } from './validaciones';

/** Reglas de negocio del catálogo de productos. */
@Injectable()
export class ProductoService {
  constructor(
    private readonly productos: ProductoRepository,
    private readonly carritos: CarritoRepository,
  ) {}

  async listar(): Promise<Producto[]> {
    const productos = await this.productos.listar();
    return productos.map(aProducto);
  }

  async obtener(idProducto: string): Promise<Producto> {
    const producto = await this.productos.buscarPorId(idProducto);
    if (!producto) {
      throw noEncontrado();
    }
    return aProducto(producto);
  }

  /** El mismo catálogo, en el formato {status, data} que usa la tienda del frontend. */
  async catalogo(): Promise<CatalogoResponse> {
    return { status: 'success', data: await this.listar() };
  }

  async crear(cuerpo: unknown): Promise<Producto> {
    const datos = validarProductoRequest(cuerpo);
    return aProducto(await this.productos.crear(datos));
  }

  async actualizar(idProducto: string, cuerpo: unknown): Promise<Producto> {
    const datos = validarProductoRequest(cuerpo);
    const producto = await this.productos.actualizar(idProducto, datos);
    if (!producto) {
      throw noEncontrado();
    }
    return aProducto(producto);
  }

  async eliminar(idProducto: string): Promise<void> {
    if (!(await this.productos.eliminar(idProducto))) {
      throw noEncontrado();
    }
    // Un producto que ya no existe tampoco puede quedarse en los carritos.
    await this.carritos.quitarProductoDeTodos(idProducto);
  }
}

function noEncontrado(): ErrorServicio {
  return ErrorServicio.noEncontrado('Producto no encontrado');
}

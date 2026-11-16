import { Injectable } from '@nestjs/common';
import { CarritoResponse } from '../models/dto';
import { ItemCarritoDB } from '../models/entities/carrito.entity';
import { ProductoDB } from '../models/entities/producto.entity';
import { CarritoRepository } from '../repositories/carrito.repository';
import { ProductoRepository } from '../repositories/producto.repository';
import { ErrorServicio } from './error-servicio';
import { aCarritoResponse } from './mappers';
import { validarCantidadRequest, validarCarritoItemRequest } from './validaciones';

/** Reglas de negocio del carrito. Cada cliente tiene el suyo, identificado por su id de Usuario. */
@Injectable()
export class CarritoService {
  constructor(
    private readonly carritos: CarritoRepository,
    private readonly productos: ProductoRepository,
  ) {}

  async obtener(idUsuario: string): Promise<CarritoResponse> {
    return this.respuesta(await this.carritos.itemsDe(idUsuario));
  }

  /** Añade unidades de un producto; si ya estaba en el carrito, se suman a las que había. */
  async añadir(idUsuario: string, cuerpo: unknown): Promise<CarritoResponse> {
    const { id_producto: idProducto, cantidad } = validarCarritoItemRequest(cuerpo);
    const producto = await this.productoExistente(idProducto);

    const items = await this.carritos.itemsDe(idUsuario);
    const item = items.find((linea) => linea.id_producto === idProducto);
    const cantidadFinal = (item?.cantidad ?? 0) + cantidad;
    comprobarStock(producto, cantidadFinal);

    if (item) {
      item.cantidad = cantidadFinal;
    } else {
      items.push({ id_producto: idProducto, cantidad });
    }
    return this.guardar(idUsuario, items);
  }

  /** Cambia las unidades de un producto que ya está en el carrito. */
  async actualizarCantidad(idUsuario: string, idProducto: string, cuerpo: unknown): Promise<CarritoResponse> {
    const { cantidad } = validarCantidadRequest(cuerpo);

    const items = await this.carritos.itemsDe(idUsuario);
    const item = items.find((linea) => linea.id_producto === idProducto);
    if (!item) {
      throw noEstaEnElCarrito();
    }
    comprobarStock(await this.productoExistente(idProducto), cantidad);

    item.cantidad = cantidad;
    return this.guardar(idUsuario, items);
  }

  async quitar(idUsuario: string, idProducto: string): Promise<CarritoResponse> {
    const items = await this.carritos.itemsDe(idUsuario);
    const resto = items.filter((linea) => linea.id_producto !== idProducto);
    if (resto.length === items.length) {
      throw noEstaEnElCarrito();
    }
    return this.guardar(idUsuario, resto);
  }

  private async guardar(idUsuario: string, items: ItemCarritoDB[]): Promise<CarritoResponse> {
    await this.carritos.guardarItems(idUsuario, items);
    return this.respuesta(items);
  }

  private async respuesta(items: ItemCarritoDB[]): Promise<CarritoResponse> {
    const productos = await this.productos.buscarVarios(items.map((linea) => linea.id_producto));
    return aCarritoResponse(items, productos);
  }

  private async productoExistente(idProducto: string): Promise<ProductoDB> {
    const producto = await this.productos.buscarPorId(idProducto);
    if (!producto) {
      throw ErrorServicio.noEncontrado('Producto no encontrado');
    }
    return producto;
  }
}

/** No se pueden llevar en el carrito más unidades de las que hay en stock. */
function comprobarStock(producto: ProductoDB, cantidad: number): void {
  if (cantidad > producto.stock) {
    throw ErrorServicio.peticionInvalida(`no hay stock suficiente (disponibles: ${producto.stock})`);
  }
}

function noEstaEnElCarrito(): ErrorServicio {
  return ErrorServicio.noEncontrado('El producto no está en el carrito');
}

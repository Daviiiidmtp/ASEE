import { Injectable } from '@nestjs/common';
import { UsuarioRemoto } from '../clients/usuario.client';
import { CompraResponse } from '../models/dto';
import { CompraRepository } from '../repositories/compra.repository';
import { ProductoRepository } from '../repositories/producto.repository';
import { ErrorServicio } from './error-servicio';
import { euros } from './mappers';
import { validarCompraRequest } from './validaciones';

/** Reglas de negocio de las compras. */
@Injectable()
export class CompraService {
  constructor(
    private readonly compras: CompraRepository,
    private readonly productos: ProductoRepository,
  ) {}

  /** Descuenta el stock del producto y deja registrada la compra del cliente. */
  async comprar(cliente: UsuarioRemoto, cuerpo: unknown): Promise<CompraResponse> {
    const { id_producto: idProducto, cantidad } = validarCompraRequest(cuerpo);

    // Descuenta el stock solo si hay suficiente (una única operación en MongoDB).
    const producto = await this.productos.reducirStock(idProducto, cantidad);
    if (!producto) {
      const existente = await this.productos.buscarPorId(idProducto);
      if (!existente) {
        throw ErrorServicio.noEncontrado('Producto no encontrado');
      }
      throw ErrorServicio.peticionInvalida(`no hay stock suficiente (disponibles: ${existente.stock})`);
    }

    try {
      await this.compras.registrar({
        id_usuario: cliente.id,
        id_producto: producto.id_producto,
        nombre_producto: producto.nombre,
        cantidad,
        precio_unitario: producto.precio,
        total: euros(producto.precio * cantidad),
        fecha: new Date(),
      });
    } catch (error) {
      // Si la compra no se pudo guardar, se devuelven las unidades al stock.
      await this.productos.reponerStock(idProducto, cantidad);
      throw error;
    }

    return {
      status: 'success',
      mensaje: `Compra realizada con éxito por ${cliente.nombre || 'Cliente'}`,
      producto_id: producto.id_producto,
    };
  }
}

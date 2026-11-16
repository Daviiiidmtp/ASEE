import { Injectable } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';
import { CarritoDB, ItemCarritoDB } from '../models/entities/carrito.entity';

/** Único acceso a la colección `carritos` de MongoDB. */
@Injectable()
export class CarritoRepository {
  constructor(@InjectModel(CarritoDB.name) private readonly carritos: Model<CarritoDB>) {}

  /** Líneas del carrito del cliente (lista vacía si todavía no tiene carrito). */
  async itemsDe(idUsuario: string): Promise<ItemCarritoDB[]> {
    const carrito = await this.carritos.findOne({ id_usuario: idUsuario }).lean<CarritoDB | null>().exec();
    return carrito ? carrito.items.map(({ id_producto, cantidad }) => ({ id_producto, cantidad })) : [];
  }

  /** Guarda las líneas del carrito del cliente; crea el carrito si no existía. */
  async guardarItems(idUsuario: string, items: ItemCarritoDB[]): Promise<void> {
    await this.carritos.updateOne({ id_usuario: idUsuario }, { $set: { items } }, { upsert: true }).exec();
  }

  /** Quita un producto de todos los carritos (cuando se elimina del catálogo). */
  async quitarProductoDeTodos(idProducto: string): Promise<void> {
    await this.carritos.updateMany({}, { $pull: { items: { id_producto: idProducto } } }).exec();
  }
}

import { Injectable } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';
import { ProductoRequest } from '../models/dto';
import { ProductoDB } from '../models/entities/producto.entity';

/** Único acceso a la colección `productos` de MongoDB. */
@Injectable()
export class ProductoRepository {
  constructor(@InjectModel(ProductoDB.name) private readonly productos: Model<ProductoDB>) {}

  listar(): Promise<ProductoDB[]> {
    return this.productos.find().sort({ id_producto: 1 }).lean<ProductoDB[]>().exec();
  }

  buscarPorId(idProducto: string): Promise<ProductoDB | null> {
    return this.productos.findOne({ id_producto: idProducto }).lean<ProductoDB | null>().exec();
  }

  buscarVarios(idsProducto: string[]): Promise<ProductoDB[]> {
    return this.productos.find({ id_producto: { $in: idsProducto } }).lean<ProductoDB[]>().exec();
  }

  contar(): Promise<number> {
    return this.productos.countDocuments().exec();
  }

  async insertarVarios(productos: ProductoDB[]): Promise<void> {
    await this.productos.insertMany(productos);
  }

  /** Guarda un producto nuevo con el siguiente identificador libre (M004, M005...). */
  async crear(datos: ProductoRequest): Promise<ProductoDB> {
    // Si dos altas coinciden a la vez, el índice único rechaza la segunda y se reintenta con otro id.
    for (let intento = 0; intento < 5; intento++) {
      const idProducto = await this.siguienteId();
      try {
        const creado = await this.productos.create({ ...datos, id_producto: idProducto });
        return creado.toObject();
      } catch (error) {
        if (!esIdDuplicado(error)) {
          throw error;
        }
      }
    }
    throw new Error('No se pudo generar un identificador de producto libre');
  }

  /** Devuelve el producto ya actualizado, o null si no existe. */
  actualizar(idProducto: string, datos: ProductoRequest): Promise<ProductoDB | null> {
    return this.productos
      .findOneAndUpdate({ id_producto: idProducto }, { $set: datos }, { returnDocument: 'after', runValidators: true })
      .lean<ProductoDB | null>()
      .exec();
  }

  /** Devuelve false si el producto no existía. */
  async eliminar(idProducto: string): Promise<boolean> {
    const resultado = await this.productos.deleteOne({ id_producto: idProducto }).exec();
    return resultado.deletedCount === 1;
  }

  /**
   * Resta unidades del stock solo si hay suficientes, todo en una operación.
   * Devuelve el producto ya actualizado, o null si no existe o no hay stock.
   */
  reducirStock(idProducto: string, cantidad: number): Promise<ProductoDB | null> {
    return this.productos
      .findOneAndUpdate(
        { id_producto: idProducto, stock: { $gte: cantidad } },
        { $inc: { stock: -cantidad } },
        { returnDocument: 'after' },
      )
      .lean<ProductoDB | null>()
      .exec();
  }

  async reponerStock(idProducto: string, cantidad: number): Promise<void> {
    await this.productos.updateOne({ id_producto: idProducto }, { $inc: { stock: cantidad } }).exec();
  }

  /** Mayor número usado en los ids con formato M<número>, más uno. */
  private async siguienteId(): Promise<string> {
    const usados = await this.productos
      .find({ id_producto: /^M\d+$/ })
      .select('id_producto')
      .lean<{ id_producto: string }[]>()
      .exec();
    const mayor = usados.reduce((maximo, producto) => Math.max(maximo, Number(producto.id_producto.slice(1))), 0);
    return `M${String(mayor + 1).padStart(3, '0')}`;
  }
}

/** Error de MongoDB por repetir un valor de un índice único. */
function esIdDuplicado(error: unknown): boolean {
  return typeof error === 'object' && error !== null && (error as { code?: unknown }).code === 11000;
}

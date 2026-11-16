import { Injectable, Logger, OnApplicationBootstrap } from '@nestjs/common';
import { ProductoDB } from '../models/entities/producto.entity';
import { ProductoRepository } from '../repositories/producto.repository';

/** Productos de ejemplo: los mismos que tenía la tienda del backend original. */
const PRODUCTOS_INICIALES: ProductoDB[] = [
  {
    id_producto: 'M001',
    nombre: 'Camiseta Oficial',
    descripcion: 'Tallas: XS/ S / M / L / XL',
    precio: 29.99,
    imagen: 'camiseta.jpg',
    stock: 150,
  },
  {
    id_producto: 'M002',
    nombre: 'Gorra Black',
    descripcion: 'Talla Única Ajustable',
    precio: 19.99,
    imagen: 'gorra.jpg',
    stock: 100,
  },
  {
    id_producto: 'M003',
    nombre: 'Sudadera Red',
    descripcion: 'Tallas: XS/ S / M / L / XL',
    precio: 49.99,
    imagen: 'sudadera.jpg',
    stock: 0,
  },
];

/**
 * Al arrancar, si el catálogo está vacío, carga los productos de ejemplo.
 * Si ya hay productos no toca nada, así que no se duplican al reiniciar.
 */
@Injectable()
export class DatosIniciales implements OnApplicationBootstrap {
  private readonly logger = new Logger('DatosIniciales');

  constructor(private readonly productos: ProductoRepository) {}

  async onApplicationBootstrap(): Promise<void> {
    if ((await this.productos.contar()) > 0) {
      return;
    }
    await this.productos.insertarVarios(PRODUCTOS_INICIALES);
    this.logger.log(`Catálogo vacío: cargados ${PRODUCTOS_INICIALES.length} productos de ejemplo`);
  }
}

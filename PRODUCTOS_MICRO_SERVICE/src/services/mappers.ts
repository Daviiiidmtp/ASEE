import { CarritoResponse, Producto } from '../models/dto';
import { ItemCarritoDB } from '../models/entities/carrito.entity';
import { ProductoDB } from '../models/entities/producto.entity';

/** Documento de MongoDB -> esquema `Producto` de la especificación. */
export function aProducto(producto: ProductoDB): Producto {
  return {
    id_producto: producto.id_producto,
    nombre: producto.nombre,
    descripcion: producto.descripcion,
    precio: producto.precio,
    imagen: producto.imagen ?? null,
    stock: producto.stock,
  };
}

/**
 * Líneas del carrito + sus productos -> esquema `CarritoResponse`, con el
 * subtotal de cada línea y el total. Una línea cuyo producto ya no existe se omite.
 */
export function aCarritoResponse(items: ItemCarritoDB[], productos: ProductoDB[]): CarritoResponse {
  const porId = new Map(productos.map((producto) => [producto.id_producto, producto]));
  const lineas = items.flatMap(({ id_producto, cantidad }) => {
    const producto = porId.get(id_producto);
    return producto ? [{ producto: aProducto(producto), cantidad, subtotal: euros(producto.precio * cantidad) }] : [];
  });
  return { items: lineas, total: euros(lineas.reduce((suma, linea) => suma + linea.subtotal, 0)) };
}

/** Redondea a céntimos (evita resultados como 59.980000000000004). */
export function euros(importe: number): number {
  return Math.round(importe * 100) / 100;
}

import { ActualizarCantidadCarritoRequest, CarritoItemRequest, CompraRequest, ProductoRequest } from '../models/dto';
import { ErrorServicio } from './error-servicio';

/** Mayor entero que admite el formato int32 de la especificación (stock y cantidad). */
const MAXIMO_INT32 = 2147483647;

/**
 * Comprueba que el cuerpo recibido cumple el esquema `ProductoRequest` de la
 * especificación y lo devuelve ya limpio (solo con los campos del esquema).
 *
 * @throws ErrorServicio 400 con el primer campo que no cumple.
 */
export function validarProductoRequest(cuerpo: unknown): ProductoRequest {
  const { nombre, descripcion, precio, imagen, stock } = objeto(cuerpo);

  if (typeof nombre !== 'string' || nombre.trim() === '') {
    throw ErrorServicio.peticionInvalida('nombre es obligatorio y debe ser un texto');
  }
  if (typeof descripcion !== 'string') {
    throw ErrorServicio.peticionInvalida('descripcion es obligatoria y debe ser un texto');
  }
  if (typeof precio !== 'number' || !Number.isFinite(precio) || precio < 0) {
    throw ErrorServicio.peticionInvalida('precio es obligatorio y debe ser un número mayor o igual que 0');
  }
  if (typeof stock !== 'number' || !Number.isInteger(stock) || stock < 0 || stock > MAXIMO_INT32) {
    throw ErrorServicio.peticionInvalida(`stock es obligatorio y debe ser un entero entre 0 y ${MAXIMO_INT32}`);
  }
  if (imagen !== undefined && imagen !== null && typeof imagen !== 'string') {
    throw ErrorServicio.peticionInvalida('imagen debe ser un texto o null');
  }

  return { nombre: nombre.trim(), descripcion, precio, imagen: imagen ?? null, stock };
}

/** Esquema `CarritoItemRequest`: qué producto se añade al carrito y cuántas unidades. */
export function validarCarritoItemRequest(cuerpo: unknown): CarritoItemRequest {
  return productoYCantidad(cuerpo);
}

/** Esquema `CompraRequest`: qué producto se compra y cuántas unidades. */
export function validarCompraRequest(cuerpo: unknown): CompraRequest {
  return productoYCantidad(cuerpo);
}

/** Cuerpo de "actualizar la cantidad de un producto del carrito": {cantidad}. */
export function validarCantidadRequest(cuerpo: unknown): ActualizarCantidadCarritoRequest {
  return { cantidad: cantidadValida(objeto(cuerpo).cantidad) };
}

function productoYCantidad(cuerpo: unknown): { id_producto: string; cantidad: number } {
  const { id_producto, cantidad } = objeto(cuerpo);
  if (typeof id_producto !== 'string' || id_producto.trim() === '') {
    throw ErrorServicio.peticionInvalida('id_producto es obligatorio y debe ser un texto');
  }
  return { id_producto, cantidad: cantidadValida(cantidad) };
}

function objeto(cuerpo: unknown): Record<string, unknown> {
  if (typeof cuerpo !== 'object' || cuerpo === null || Array.isArray(cuerpo)) {
    throw ErrorServicio.peticionInvalida('el cuerpo debe ser un objeto JSON');
  }
  return cuerpo as Record<string, unknown>;
}

function cantidadValida(cantidad: unknown): number {
  if (typeof cantidad !== 'number' || !Number.isInteger(cantidad) || cantidad < 1 || cantidad > MAXIMO_INT32) {
    throw ErrorServicio.peticionInvalida(`cantidad es obligatoria y debe ser un entero entre 1 y ${MAXIMO_INT32}`);
  }
  return cantidad;
}

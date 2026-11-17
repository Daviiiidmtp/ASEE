import { auth } from '../firebase/firebaseConfig';

const API_BASE_URL = import.meta.env.VITE_URL_MICRO_SERVICE_PRODUCTOS_BASE;

// ------------------------------------------------------------------ peticiones

const obtenerToken = async () => {
  if (!auth.currentUser) {
    throw new Error('Debes iniciar sesión.');
  }
  return auth.currentUser.getIdToken();
};

// Hace la petición a Productos. Los errores llegan como { mensaje: "..." }.
const peticion = async (path, { method = 'GET', body, conToken = false } = {}) => {
  if (!API_BASE_URL) {
    throw new Error('Falta VITE_URL_MICRO_SERVICE_PRODUCTOS_BASE en el .env del frontend (reinicia Vite después de añadirla).');
  }
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (conToken) headers.Authorization = `Bearer ${await obtenerToken()}`;

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (!response.ok) {
    const data = await response.json().catch(() => ({}));
    const error = new Error(data.mensaje || `El servicio de productos respondió ${response.status} en ${path}.`);
    error.status = response.status;
    throw error;
  }
  return response.json();
};

const ruta = (base, id) => `${base}/${encodeURIComponent(id)}`;

// Ruta pública de la imagen de un producto (las imágenes están en /public).
export const imagenProducto = (producto) => (producto?.imagen ? `/${producto.imagen}` : null);

// ------------------------------------------------------------------ catálogo (público)

// Productos de la tienda: [{ id_producto, nombre, descripcion, precio, imagen, stock }]
export const obtenerCatalogo = async () => (await peticion('/api/merchandising')).data;

// ------------------------------------------------------------------ productos (administradores)

export const obtenerProductos = () => peticion('/api/productos');

// datos: { nombre, descripcion, precio, imagen, stock }
export const crearProducto = (datos) =>
  peticion('/api/productos', { method: 'POST', body: datos, conToken: true });

export const actualizarProducto = (idProducto, datos) =>
  peticion(ruta('/api/productos', idProducto), { method: 'PUT', body: datos, conToken: true });

export const eliminarProducto = (idProducto) =>
  peticion(ruta('/api/productos', idProducto), { method: 'DELETE', conToken: true });

// ------------------------------------------------------------------ carrito (clientes)

// Carrito del cliente: { items: [{ producto, cantidad, subtotal }], total }
export const obtenerCarrito = () => peticion('/api/carrito', { conToken: true });

// Si el producto ya estaba en el carrito, el servicio suma las unidades.
export const anadirAlCarrito = (idProducto, cantidad = 1) =>
  peticion('/api/carrito/items', {
    method: 'POST', body: { id_producto: idProducto, cantidad }, conToken: true,
  });

export const cambiarCantidadCarrito = (idProducto, cantidad) =>
  peticion(ruta('/api/carrito/items', idProducto), {
    method: 'PUT', body: { cantidad }, conToken: true,
  });

export const quitarDelCarrito = (idProducto) =>
  peticion(ruta('/api/carrito/items', idProducto), { method: 'DELETE', conToken: true });

// ------------------------------------------------------------------ compras (clientes)

export const comprarProducto = (idProducto, cantidad) =>
  peticion('/api/merchandising/comprar', {
    method: 'POST', body: { id_producto: idProducto, cantidad }, conToken: true,
  });

// Compra todo el carrito. Productos compra producto a producto, así que cada línea se compra
// por separado y, si sale bien, se quita del carrito. Las que fallan (p. ej. sin stock) se
// quedan en el carrito para que el cliente decida.
// Devuelve { comprados: [nombre], fallidos: [{ nombre, mensaje }] }
export const comprarCarrito = async (carrito) => {
  const comprados = [];
  const fallidos = [];

  for (const { producto, cantidad } of carrito.items) {
    try {
      await comprarProducto(producto.id_producto, cantidad);
    } catch (error) {
      fallidos.push({ nombre: producto.nombre, mensaje: error.message });
      continue;
    }
    comprados.push(producto.nombre);
    // Ya está comprado: si no se pudiera quitar del carrito no es un fallo de la compra.
    await quitarDelCarrito(producto.id_producto).catch(() => {});
  }

  return { comprados, fallidos };
};

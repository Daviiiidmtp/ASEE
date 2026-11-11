import { auth } from '../firebase/firebaseConfig';

const API_BASE_URL = import.meta.env.VITE_URL_MICRO_SERVICE_ESPACIOS_BASE;

// ------------------------------------------------------------------ peticiones

const obtenerToken = async () => {
  if (!auth.currentUser) {
    throw new Error('Debes iniciar sesión.');
  }
  return auth.currentUser.getIdToken();
};

// Hace la petición a Espacios. Los errores llegan como { mensaje: "..." }.
const peticion = async (path, { method = 'GET', body, conToken = false } = {}) => {
  if (!API_BASE_URL) {
    throw new Error('Falta VITE_URL_MICRO_SERVICE_ESPACIOS_BASE en el .env del frontend (reinicia Vite después de añadirla).');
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
    const error = new Error(data.mensaje || `El servicio de espacios respondió ${response.status} en ${path}.`);
    error.status = response.status;
    throw error;
  }
  return response.json();
};

// ------------------------------------------------------------------ espacios

// Todos los espacios: [{ id, tipo, tamaño, ubicacion, dimensiones, precio, capacidad_maxima,
// disponibilidad, id_festival, descripcion, servicios: [] }]
export const obtenerEspacios = () => peticion('/api/espacios');

export const obtenerEspacio = (id) => peticion(`/api/espacios/${encodeURIComponent(id)}`);

// datos: { tipo, tamaño, ubicacion, dimensiones, precio, capacidad_maxima, disponibilidad,
//          id_festival, descripcion, servicios } (solo administradores)
export const crearEspacio = (datos) =>
  peticion('/api/espacios', { method: 'POST', body: datos, conToken: true });

export const actualizarEspacio = (id, datos) =>
  peticion(`/api/espacios/${encodeURIComponent(id)}`, { method: 'PUT', body: datos, conToken: true });

export const eliminarEspacio = (id) =>
  peticion(`/api/espacios/${encodeURIComponent(id)}`, { method: 'DELETE', conToken: true });

// ------------------------------------------------------------------ alquileres

// datos: { proveedor_id (id de Usuario), evento_id, negocio, contacto, fecha_ini, fecha_fin, comentarios }
export const solicitarAlquiler = (idEspacio, datos) =>
  peticion(`/api/espacios/${encodeURIComponent(idEspacio)}/alquileres`, {
    method: 'POST', body: datos, conToken: true,
  });

// Alquileres del proveedor por su id de Usuario
export const obtenerAlquileresProveedor = (idProveedor) =>
  peticion(`/api/proveedores/${encodeURIComponent(idProveedor)}/alquileres`, { conToken: true });

// El proveedor cancela su alquiler pendiente o confirmado: el espacio queda libre en esas fechas
export const cancelarAlquiler = (idAlquiler) =>
  peticion(`/api/alquileres/${encodeURIComponent(idAlquiler)}`, {
    method: 'PATCH', body: { estado: 'cancelado' }, conToken: true,
  });

export const ALQUILER_ACTIVO = ['pendiente', 'confirmado'];

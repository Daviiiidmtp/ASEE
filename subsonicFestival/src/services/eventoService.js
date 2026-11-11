import { auth } from '../firebase/firebaseConfig';
import { obtenerArtistas } from './artistaService';

const API_BASE_URL = import.meta.env.VITE_URL_MICRO_SERVICE_EVENTOS_BASE;

const MESES = [
  'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
  'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre',
];

// ------------------------------------------------------------------ peticiones

const obtenerToken = async () => {
  if (!auth.currentUser) {
    throw new Error('Debes iniciar sesión.');
  }
  return auth.currentUser.getIdToken();
};

// Hace la petición a Eventos. Los errores llegan como { mensaje: "..." }.
const peticion = async (path, { method = 'GET', body, conToken = false } = {}) => {
  if (!API_BASE_URL) {
    throw new Error('Falta VITE_URL_MICRO_SERVICE_EVENTOS_BASE en el .env del frontend (reinicia Vite después de añadirla).');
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
    const error = new Error(data.mensaje || `El servicio de eventos respondió ${response.status} en ${path}.`);
    error.status = response.status;
    throw error;
  }
  return response.json();
};

// ------------------------------------------------------------------ conversión

// "18 – 27 Julio 2026" o "28 Julio – 3 Agosto 2026" (fechas en UTC)
export const formatearFechas = (inicioIso, finIso) => {
  const inicio = new Date(inicioIso);
  const fin = new Date(finIso);
  if (Number.isNaN(inicio.getTime()) || Number.isNaN(fin.getTime())) return '';

  const diaFin = `${fin.getUTCDate()} ${MESES[fin.getUTCMonth()]} ${fin.getUTCFullYear()}`;
  if (inicio.getUTCFullYear() !== fin.getUTCFullYear()) {
    return `${inicio.getUTCDate()} ${MESES[inicio.getUTCMonth()]} ${inicio.getUTCFullYear()} – ${diaFin}`;
  }
  if (inicio.getUTCMonth() !== fin.getUTCMonth()) {
    return `${inicio.getUTCDate()} ${MESES[inicio.getUTCMonth()]} – ${diaFin}`;
  }
  return `${inicio.getUTCDate()} – ${diaFin}`;
};

// El país es la última parte de la ubicación: "Dreamville Grounds, Boom, Bélgica" -> "Bélgica"
const extraerPais = (ubicacion = '') => {
  const partes = ubicacion.split(',').map((p) => p.trim()).filter(Boolean);
  return partes.length > 1 ? partes[partes.length - 1] : '';
};

// Agrupa los horarios por escenario: [{ stage, acts: [{ artist, time, ... }] }]
const agruparHorarios = (horarios = [], nombresArtistas = {}) => {
  const escenarios = [];
  [...horarios]
    .sort((a, b) => (a.hora || '').localeCompare(b.hora || ''))
    .forEach((h) => {
      let escenario = escenarios.find((e) => e.stage === h.stage);
      if (!escenario) {
        escenario = { stage: h.stage, acts: [] };
        escenarios.push(escenario);
      }
      escenario.acts.push({
        artist: nombresArtistas[h.id_artista] || `Artista ${h.id_artista}`,
        time: h.hora,
        id_artista: h.id_artista,
        id_espacio: h.id_espacio,
        id_horario: h.id_horario,
      });
    });
  return escenarios;
};

const precioDePase = (pases = [], nombre) =>
  pases.find((p) => p.nombre.toLowerCase() === nombre.toLowerCase())?.precio;

// Festival de Eventos -> formato que usan las páginas
export const festivalAVista = (f, nombresArtistas = {}) => ({
  id: f.id_festival,
  titulo: f.nombre_evento,
  ubicacion: f.ubicacion,
  pais: extraerPais(f.ubicacion),
  fechas: formatearFechas(f.fecha_inicio, f.fecha_fin),
  fechaInicio: f.fecha_inicio,
  fechaFin: f.fecha_fin,
  desc: f.descripcion || '',
  img: f.url_imagen || '',
  pases: f.pases || [],
  precios: {
    day: precioDePase(f.pases, 'Day Pass'),
    weekend: precioDePase(f.pases, 'Weekend Pass'),
  },
  horarios: agruparHorarios(f.horarios, nombresArtistas),
  servicios: [],
});

// Nombres de los artistas por id. Si Artistas no responde, se muestran sin nombre.
const obtenerNombresArtistas = async () => {
  try {
    const artistas = await obtenerArtistas();
    return Object.fromEntries(artistas.map((a) => [a.id_artista, a.nombre]));
  } catch {
    return {};
  }
};

// ------------------------------------------------------------------ festivales

export const obtenerFestivales = async () => {
  const [festivales, nombres] = await Promise.all([peticion('/api/festivales'), obtenerNombresArtistas()]);
  return festivales.map((f) => festivalAVista(f, nombres));
};

// fecha: "AAAA-MM" o "AAAA-MM-DD"
export const buscarFestivales = async ({ q, fecha, ubicacion } = {}) => {
  const params = new URLSearchParams();
  if (q) params.append('q', q);
  if (fecha) params.append('fecha', fecha);
  if (ubicacion) params.append('ubicacion', ubicacion);
  const [festivales, nombres] = await Promise.all([
    peticion(`/api/festivales/busqueda?${params.toString()}`),
    obtenerNombresArtistas(),
  ]);
  return festivales.map((f) => festivalAVista(f, nombres));
};

// Devuelve null si el festival no existe. Los servicios vienen de Espacios: si no
// responde, el festival se muestra sin servicios.
export const obtenerFestival = async (id) => {
  try {
    const [festival, nombres, servicios] = await Promise.all([
      peticion(`/api/festivales/${encodeURIComponent(id)}`),
      obtenerNombresArtistas(),
      peticion(`/api/festivales/${encodeURIComponent(id)}/servicios`).catch(() => ({ servicios: [] })),
    ]);
    return { ...festivalAVista(festival, nombres), servicios: servicios.servicios || [] };
  } catch (error) {
    if (error.status === 404) return null;
    throw error;
  }
};

// Pases del festival en el formato de la pestaña de pases: [{ tipo, precio }]
export const obtenerPasesFestival = async (id) => {
  const pases = await peticion(`/api/festivales/${encodeURIComponent(id)}/pases`);
  return pases.map((p) => ({ id_pase: p.id_pase, tipo: p.nombre, precio: p.precio }));
};

// Crea los pases "Day Pass" y "Weekend Pass" que no existan en el festival y
// actualiza el precio de los que han cambiado. Devuelve sus ids.
const guardarPases = async (pasesActuales, precioDia, precioFinde) => {
  const ids = [];
  for (const [nombre, precio] of [['Day Pass', precioDia], ['Weekend Pass', precioFinde]]) {
    const existente = pasesActuales.find((p) => p.nombre === nombre);
    if (existente && Number(existente.precio) === Number(precio)) {
      ids.push(existente.id_pase);
    } else if (existente) {
      await peticion(`/api/pases/${existente.id_pase}`, {
        method: 'PUT', body: { nombre, precio: Number(precio) }, conToken: true,
      });
      ids.push(existente.id_pase);
    } else {
      const pase = await peticion('/api/pases', {
        method: 'POST', body: { nombre, precio: Number(precio) }, conToken: true,
      });
      ids.push(pase.id_pase);
    }
  }
  // Los demás pases que ya tuviera el festival se mantienen
  pasesActuales
    .filter((p) => !['Day Pass', 'Weekend Pass'].includes(p.nombre))
    .forEach((p) => ids.push(p.id_pase));
  return ids;
};

// datos: { titulo, ubicacion, fechaInicio, fechaFin (AAAA-MM-DD), desc, img,
//          precioDia, precioFinde, horarios: [{ stage, acts: [{ id_artista, id_espacio, time }] }] }
// idFestival: null para crear, o el id del festival que se edita.
// Al crear, Eventos registra también los horarios en Artistas. Al editar solo se guardan
// los datos del festival: los horarios se guardan aparte en Artistas (botones "+" y X).
export const guardarFestival = async (datos, idFestival = null, pasesActuales = []) => {
  const idsPases = await guardarPases(pasesActuales, datos.precioDia, datos.precioFinde);
  const cuerpo = {
    nombre_evento: datos.titulo,
    fecha_inicio: `${datos.fechaInicio}T00:00:00Z`,
    fecha_fin: `${datos.fechaFin}T23:59:00Z`,
    ubicacion: datos.ubicacion,
    descripcion: datos.desc,
    url_imagen: datos.img,
    ids_pases: idsPases,
  };
  if (!idFestival) {
    cuerpo.horarios = datos.horarios.flatMap((escenario) => escenario.acts.map((acto) => ({
      id_espacio: Number(acto.id_espacio),
      id_artista: Number(acto.id_artista),
      stage: escenario.stage,
      hora: acto.time,
    })));
  }
  return idFestival
    ? peticion(`/api/festivales/${idFestival}`, { method: 'PUT', body: cuerpo, conToken: true })
    : peticion('/api/festivales', { method: 'POST', body: cuerpo, conToken: true });
};

export const eliminarFestival = (id) =>
  peticion(`/api/festivales/${id}`, { method: 'DELETE', conToken: true });

// ------------------------------------------------------------------ entradas

// datos: { id_festival, evento, fecha, lugar, tipo, precio, comprador_nombre, comprador_email }
export const comprarEntrada = (datos) =>
  peticion('/api/entradas', { method: 'POST', body: datos, conToken: true });

// Las entradas del usuario (un administrador recibe todas)
export const obtenerMisEntradas = () => peticion('/api/entradas', { conToken: true });

export const obtenerEntrada = (id) =>
  peticion(`/api/entradas/${encodeURIComponent(id)}`, { conToken: true });

// El comprador pide cancelar su entrada: pasa a cancelacion_solicitada
export const solicitarCancelacion = (id) =>
  peticion(`/api/entradas/${encodeURIComponent(id)}`, {
    method: 'PATCH', body: { estado: 'cancelacion_solicitada' }, conToken: true,
  });

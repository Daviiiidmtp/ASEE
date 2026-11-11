import { auth } from '../firebase/firebaseConfig';

const API_BASE_URL = import.meta.env.VITE_URL_MICRO_SERVICE_ARTISTA_BASE;

const obtenerJson = async (path) => {
  const response = await fetch(`${API_BASE_URL}${path}`);
  if (!response.ok) {
    const data = await response.json().catch(() => ({}));
    throw new Error(data.mensaje || 'No se pudo conectar con el servicio de artistas.');
  }
  return response.json();
};

// Lista de artistas tal como la devuelve el microservicio: [{ id_artista, nombre, ... }]
export const obtenerArtistas = () => obtenerJson('/api/artistas');

// Devuelve los artistas con sus canciones en el formato que usa la sección de música:
// { id, nombre, img, tags, playlist: [{ num, titulo, videoId, url }] }
// Solo los que tienen canciones: los artistas del cartel sin playlist no salen aquí.
export const obtenerMusicaFestival = async () => {
  const [artistas, canciones] = await Promise.all([
    obtenerJson('/api/artistas'),
    obtenerJson('/api/canciones'),
  ]);

  return artistas.map((artista) => ({
    id: artista.id_artista,
    nombre: artista.nombre,
    img: artista.imgUrl,
    tags: artista.genero_musical || [],
    playlist: canciones
      .filter((cancion) => cancion.id_artista === artista.id_artista)
      .map((cancion, index) => ({
        num: String(index + 1).padStart(2, '0'),
        titulo: cancion.titulo,
        videoId: cancion.videoId,
        url: cancion.url,
      })),
  })).filter((artista) => artista.playlist.length > 0);
};

// Crea un horario en Artistas, o lo actualiza si trae id_horario (solo administradores).
// horario: { id_horario?, id_festival, id_espacio, id_artista, stage, hora }
export const guardarHorario = async ({ id_horario, ...horario }) => {
  if (!auth.currentUser) {
    throw new Error('Debes iniciar sesión.');
  }
  const token = await auth.currentUser.getIdToken();
  const response = await fetch(`${API_BASE_URL}${id_horario ? `/api/horarios/${id_horario}` : '/api/horarios'}`, {
    method: id_horario ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(horario),
  });
  if (!response.ok) {
    const data = await response.json().catch(() => ({}));
    throw new Error(data.mensaje || `El servicio de artistas respondió ${response.status}.`);
  }
  return response.json();
};

// Elimina un horario de Artistas (solo administradores).
export const eliminarHorario = async (idHorario) => {
  if (!auth.currentUser) {
    throw new Error('Debes iniciar sesión.');
  }
  const token = await auth.currentUser.getIdToken();
  const response = await fetch(`${API_BASE_URL}/api/horarios/${idHorario}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!response.ok) {
    const data = await response.json().catch(() => ({}));
    throw new Error(data.mensaje || `El servicio de artistas respondió ${response.status}.`);
  }
  return response.json();
};

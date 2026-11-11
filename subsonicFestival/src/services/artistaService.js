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

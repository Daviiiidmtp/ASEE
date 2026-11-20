// Artistas favoritos ("me gusta"), guardados solo en el navegador (localStorage).
// Se marcan desde la página de cada evento, así que cada favorito es un artista
// dentro de un festival. Cada usuario de Firebase tiene su propia lista:
// subsonic_favoritos_<uid> = [{ id_artista, nombre, id_festival, festival, fecha_favorito }]

const PREFIJO = 'subsonic_favoritos_';

const clave = (uid) => `${PREFIJO}${uid}`;

const esElMismo = (fav, idArtista, idFestival) =>
  fav.id_artista === idArtista && fav.id_festival === idFestival;

export const obtenerFavoritos = (uid) => {
  if (!uid) return [];
  try {
    const lista = JSON.parse(localStorage.getItem(clave(uid)) || '[]');
    return Array.isArray(lista) ? lista : [];
  } catch {
    return [];
  }
};

const guardar = (uid, lista) => {
  try {
    localStorage.setItem(clave(uid), JSON.stringify(lista));
  } catch (error) {
    console.error('No se pudieron guardar los favoritos:', error);
  }
  return lista;
};

export const esFavorito = (lista, idArtista, idFestival) =>
  lista.some((fav) => esElMismo(fav, idArtista, idFestival));

// Añade el artista del festival si no estaba y lo quita si ya estaba. Devuelve la lista nueva.
// artista: { id_artista, nombre }   festival: { id, titulo }
export const alternarFavorito = (uid, artista, festival) => {
  const lista = obtenerFavoritos(uid);
  if (esFavorito(lista, artista.id_artista, festival.id)) {
    return guardar(uid, lista.filter((fav) => !esElMismo(fav, artista.id_artista, festival.id)));
  }
  return guardar(uid, [
    ...lista,
    {
      id_artista: artista.id_artista,
      nombre: artista.nombre,
      id_festival: festival.id,
      festival: festival.titulo,
      fecha_favorito: new Date().toISOString(),
    },
  ]);
};

export const eliminarFavorito = (uid, idArtista, idFestival) =>
  guardar(uid, obtenerFavoritos(uid).filter((fav) => !esElMismo(fav, idArtista, idFestival)));

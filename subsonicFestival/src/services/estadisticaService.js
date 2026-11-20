const API_BASE_URL = import.meta.env.VITE_URL_MICRO_SERVICE_UTILIDADES_BASE;

// Estadísticas públicas de la página principal (no necesitan token).
// Utilidades devuelve una lista con un solo elemento:
// [{ numero_de_festivales, numero_de_artistas, numero_de_asistentes, numero_de_escenarios }]
export const obtenerEstadisticasFestivales = async () => {
  if (!API_BASE_URL) {
    throw new Error('Falta VITE_URL_MICRO_SERVICE_UTILIDADES_BASE en el .env del frontend (reinicia Vite después de añadirla).');
  }

  const response = await fetch(`${API_BASE_URL}/api/estadisticas/festivales`);
  if (!response.ok) {
    const data = await response.json().catch(() => ({}));
    throw new Error(data.mensaje || `El servicio de utilidades respondió ${response.status}.`);
  }

  const lista = await response.json();
  const datos = Array.isArray(lista) ? lista[0] : null;
  return {
    festivales: Number(datos?.numero_de_festivales) || 0,
    artistas: Number(datos?.numero_de_artistas) || 0,
    asistentes: Number(datos?.numero_de_asistentes) || 0,
    escenarios: Number(datos?.numero_de_escenarios) || 0,
  };
};

package es.subsonic.espacios.dao;

/** Filtros de GET /espacios. Un filtro a null no se aplica. */
public record FiltroEspacios(
        String tipo,
        String tamano,
        String ubicacion,
        Double precioMin,
        Double precioMax,
        Integer idFestival,
        Boolean disponibilidad) {
}

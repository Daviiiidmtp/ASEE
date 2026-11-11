package es.subsonic.espacios.models.entities;

/** Fila de la tabla espacios. */
public record EspacioDB(
        Integer id,
        String tipo,
        String tamano,
        String ubicacion,
        String dimensiones,
        double precio,
        int capacidadMaxima,
        boolean disponibilidad,
        int idFestival,
        String descripcion) {
}

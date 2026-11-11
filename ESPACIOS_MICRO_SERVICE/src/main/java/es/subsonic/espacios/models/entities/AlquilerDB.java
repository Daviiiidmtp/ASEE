package es.subsonic.espacios.models.entities;

import java.time.OffsetDateTime;

/** Fila de la tabla alquileres. precioEspacio y dimensionesEspacio son los del espacio al solicitarlo. */
public record AlquilerDB(
        Integer idAlquiler,
        int idEspacio,
        String proveedorId,
        int eventoId,
        String negocio,
        String contacto,
        OffsetDateTime fechaIni,
        OffsetDateTime fechaFin,
        String comentarios,
        String estado,
        double precioEspacio,
        String dimensionesEspacio) {
}

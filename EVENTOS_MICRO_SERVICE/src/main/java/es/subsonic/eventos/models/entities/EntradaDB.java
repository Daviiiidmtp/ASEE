package es.subsonic.eventos.models.entities;

/** Fila de la tabla entradas. */
public record EntradaDB(
        String idEntrada,
        int idFestival,
        String evento,
        String fecha,
        String lugar,
        String tipo,
        double precio,
        String estado,
        String compradorNombre,
        String compradorEmail,
        String codigoQr,
        boolean solicitudCancelacion) {
}

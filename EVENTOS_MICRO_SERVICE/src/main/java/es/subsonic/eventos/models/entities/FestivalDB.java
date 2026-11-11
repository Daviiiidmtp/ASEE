package es.subsonic.eventos.models.entities;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Fila de la tabla festivales, con sus patrocinadores (festival_patrocinadores)
 * y los ids de sus pases (festival_pases).
 */
public record FestivalDB(
        Integer idFestival,
        String nombreEvento,
        OffsetDateTime fechaInicio,
        OffsetDateTime fechaFin,
        String ubicacion,
        String espaciosUtilizados,
        String descripcion,
        String urlImagen,
        List<String> patrocinadores,
        List<Integer> idsPases) {

    public FestivalDB conId(int id) {
        return new FestivalDB(id, nombreEvento, fechaInicio, fechaFin, ubicacion, espaciosUtilizados,
                descripcion, urlImagen, patrocinadores, idsPases);
    }
}

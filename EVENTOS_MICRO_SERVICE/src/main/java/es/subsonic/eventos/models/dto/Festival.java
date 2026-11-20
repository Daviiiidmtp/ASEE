package es.subsonic.eventos.models.dto;

import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema Festival. */
public record Festival(
        @JsonProperty("id_festival") Integer idFestival,
        @JsonProperty("nombre_evento") String nombreEvento,
        @JsonProperty("fecha_inicio") OffsetDateTime fechaInicio,
        @JsonProperty("fecha_fin") OffsetDateTime fechaFin,
        @JsonProperty("ubicacion") String ubicacion,
        @JsonProperty("espacios_utilizados") String espaciosUtilizados,
        @JsonProperty("horarios") List<Horario> horarios,
        @JsonProperty("patrocinadores") List<String> patrocinadores,
        @JsonProperty("descripcion") String descripcion,
        @JsonProperty("url_imagen") String urlImagen,
        @JsonProperty("pases") List<Pase> pases,
        @JsonProperty("entradas_vendidas") Integer entradasVendidas) {
}

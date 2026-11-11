package es.subsonic.eventos.models.dto;

import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Esquema FestivalRequest (cuerpo de POST y PUT /festivales). */
public record FestivalRequest(
        @JsonProperty("nombre_evento") @NotBlank String nombreEvento,
        @JsonProperty("fecha_inicio") @NotNull OffsetDateTime fechaInicio,
        @JsonProperty("fecha_fin") @NotNull OffsetDateTime fechaFin,
        @JsonProperty("ubicacion") @NotBlank String ubicacion,
        @JsonProperty("espacios_utilizados") String espaciosUtilizados,
        @JsonProperty("patrocinadores") List<@NotBlank String> patrocinadores,
        @JsonProperty("descripcion") String descripcion,
        @JsonProperty("url_imagen") String urlImagen,
        @JsonProperty("ids_pases") List<@NotNull @Min(1) Integer> idsPases,
        @JsonProperty("horarios") List<@Valid @NotNull HorarioFestivalRequest> horarios) {
}

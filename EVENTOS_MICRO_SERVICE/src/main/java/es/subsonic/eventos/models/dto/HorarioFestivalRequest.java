package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Esquema HorarioFestivalRequest: horario enviado dentro de un FestivalRequest. */
public record HorarioFestivalRequest(
        @JsonProperty("id_horario") @Min(1) Integer idHorario,
        @JsonProperty("id_espacio") @NotNull @Min(1) Integer idEspacio,
        @JsonProperty("id_artista") @NotNull @Min(1) Integer idArtista,
        @JsonProperty("stage") @NotBlank String stage,
        @JsonProperty("hora") @NotNull @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$",
                message = "debe tener el formato HH:MM") String hora) {
}

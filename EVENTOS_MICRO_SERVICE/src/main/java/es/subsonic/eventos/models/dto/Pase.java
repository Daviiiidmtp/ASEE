package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema Pase. */
public record Pase(
        @JsonProperty("id_pase") Integer idPase,
        @JsonProperty("nombre") String nombre,
        @JsonProperty("precio") Double precio) {
}

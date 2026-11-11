package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema CalendarioItem (GET /festivales/calendario). */
public record CalendarioItem(
        @JsonProperty("id") String id,
        @JsonProperty("titulo") String titulo,
        @JsonProperty("fechas") String fechas) {
}

package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema Usuario (datos del comprador). */
public record Usuario(
        @JsonProperty("nombre") String nombre,
        @JsonProperty("apellidos") String apellidos,
        @JsonProperty("email") String email) {
}

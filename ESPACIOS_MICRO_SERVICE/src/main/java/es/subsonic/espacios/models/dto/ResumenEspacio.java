package es.subsonic.espacios.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema ResumenEspacio: precio y dimensiones del espacio alquilado. */
public record ResumenEspacio(
        @JsonProperty("precio") Double precio,
        @JsonProperty("dimensiones") String dimensiones) {
}

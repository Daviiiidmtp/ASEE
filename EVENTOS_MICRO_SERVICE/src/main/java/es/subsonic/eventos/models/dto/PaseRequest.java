package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Esquema PaseRequest (cuerpo de POST y PUT /pases). */
public record PaseRequest(
        @JsonProperty("nombre") @NotBlank String nombre,
        @JsonProperty("precio") @NotNull @PositiveOrZero Double precio) {
}

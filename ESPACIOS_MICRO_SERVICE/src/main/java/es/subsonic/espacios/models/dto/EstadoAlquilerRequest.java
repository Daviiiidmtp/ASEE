package es.subsonic.espacios.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Esquema EstadoAlquilerRequest (cuerpo de PATCH /alquileres/{id_alquiler}). */
public record EstadoAlquilerRequest(
        @JsonProperty("estado") @NotNull @Pattern(regexp = "pendiente|confirmado|cancelado|finalizado",
                message = "debe ser pendiente, confirmado, cancelado o finalizado") String estado) {
}

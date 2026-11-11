package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Esquema EstadoEntradaRequest: cuerpo de PATCH /entradas/{id_entrada}. */
public record EstadoEntradaRequest(
        @JsonProperty("estado") @NotNull @Pattern(regexp = "activa|cancelacion_solicitada|cancelada",
                message = "debe ser activa, cancelacion_solicitada o cancelada") String estado) {
}

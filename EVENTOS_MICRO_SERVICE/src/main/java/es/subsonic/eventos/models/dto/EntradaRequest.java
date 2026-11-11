package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

/** Esquema EntradaRequest (cuerpo de POST y PUT /entradas). */
public record EntradaRequest(
        @JsonProperty("id_festival") @NotNull @Min(1) Integer idFestival,
        @JsonProperty("evento") @NotBlank String evento,
        @JsonProperty("fecha") @NotBlank String fecha,
        @JsonProperty("lugar") @NotBlank String lugar,
        @JsonProperty("tipo") @NotBlank String tipo,
        @JsonProperty("precio") @NotNull @PositiveOrZero Double precio,
        @JsonProperty("estado") @Pattern(regexp = "activa|cancelacion_solicitada|cancelada",
                message = "debe ser activa, cancelacion_solicitada o cancelada") String estado,
        @JsonProperty("comprador_nombre") @NotBlank String compradorNombre,
        @JsonProperty("comprador_email") @NotBlank @Email String compradorEmail,
        @JsonProperty("solicitud_cancelacion") Boolean solicitudCancelacion) {
}

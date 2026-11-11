package es.subsonic.espacios.models.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Esquema EspacioRequest (cuerpo de POST y PUT /espacios). El id es de solo lectura:
 * en POST se ignora y en PUT, si se envía, tiene que coincidir con el de la URL.
 */
public record EspacioRequest(
        @JsonProperty("id") Integer id,
        @JsonProperty("tipo") @NotBlank String tipo,
        @JsonProperty("tamaño") String tamano,
        @JsonProperty("ubicacion") String ubicacion,
        @JsonProperty("dimensiones") String dimensiones,
        @JsonProperty("precio") @NotNull @PositiveOrZero Double precio,
        @JsonProperty("capacidad_maxima") @NotNull @Min(1) Integer capacidadMaxima,
        @JsonProperty("disponibilidad") @NotNull Boolean disponibilidad,
        @JsonProperty("id_festival") @NotNull @Min(1) Integer idFestival,
        @JsonProperty("descripcion") String descripcion,
        @JsonProperty("servicios") List<@NotBlank String> servicios) {
}

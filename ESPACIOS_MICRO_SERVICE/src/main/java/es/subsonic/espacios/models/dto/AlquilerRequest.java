package es.subsonic.espacios.models.dto;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Esquema AlquilerRequest (cuerpo de POST /espacios/{id_espacio}/alquileres). */
public record AlquilerRequest(
        @JsonProperty("proveedor_id") @NotBlank String proveedorId,
        @JsonProperty("evento_id") @NotNull @Min(1) Integer eventoId,
        @JsonProperty("negocio") String negocio,
        @JsonProperty("contacto") String contacto,
        @JsonProperty("fecha_ini") @NotNull OffsetDateTime fechaIni,
        @JsonProperty("fecha_fin") @NotNull OffsetDateTime fechaFin,
        @JsonProperty("comentarios") String comentarios) {
}

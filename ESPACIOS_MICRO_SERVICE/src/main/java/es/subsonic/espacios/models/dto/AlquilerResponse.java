package es.subsonic.espacios.models.dto;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema AlquilerResponse (Alquiler más el resumen del espacio). */
public record AlquilerResponse(
        @JsonProperty("id_alquiler") Integer idAlquiler,
        @JsonProperty("proveedor_id") String proveedorId,
        @JsonProperty("evento_id") Integer eventoId,
        @JsonProperty("negocio") String negocio,
        @JsonProperty("contacto") String contacto,
        @JsonProperty("fecha_ini") OffsetDateTime fechaIni,
        @JsonProperty("fecha_fin") OffsetDateTime fechaFin,
        @JsonProperty("comentarios") String comentarios,
        @JsonProperty("estado") String estado,
        @JsonProperty("resumenEspacio") ResumenEspacio resumenEspacio) {
}

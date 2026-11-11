package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema ProveedorEvento (GET /festivales/{id_festival}/proveedores). */
public record ProveedorEvento(
        @JsonProperty("proveedor_nombre") String proveedorNombre,
        @JsonProperty("servicio_tipo") String servicioTipo,
        @JsonProperty("descripcion") String descripcion,
        @JsonProperty("ubicacion_parcela") String ubicacionParcela) {
}

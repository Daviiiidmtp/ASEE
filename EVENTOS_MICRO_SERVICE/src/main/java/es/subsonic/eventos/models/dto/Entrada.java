package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema Entrada. */
public record Entrada(
        @JsonProperty("id_entrada") String idEntrada,
        @JsonProperty("id_festival") Integer idFestival,
        @JsonProperty("evento") String evento,
        @JsonProperty("fecha") String fecha,
        @JsonProperty("lugar") String lugar,
        @JsonProperty("tipo") String tipo,
        @JsonProperty("precio") Double precio,
        @JsonProperty("estado") String estado,
        @JsonProperty("comprador_nombre") String compradorNombre,
        @JsonProperty("comprador_email") String compradorEmail,
        @JsonProperty("codigo_qr") String codigoQr,
        @JsonProperty("solicitud_cancelacion") Boolean solicitudCancelacion) {
}

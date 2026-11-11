package es.subsonic.espacios.models.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema Espacio. */
public record Espacio(
        @JsonProperty("id") Integer id,
        @JsonProperty("tipo") String tipo,
        @JsonProperty("tamaño") String tamano,
        @JsonProperty("ubicacion") String ubicacion,
        @JsonProperty("dimensiones") String dimensiones,
        @JsonProperty("precio") Double precio,
        @JsonProperty("capacidad_maxima") Integer capacidadMaxima,
        @JsonProperty("disponibilidad") Boolean disponibilidad,
        @JsonProperty("id_festival") Integer idFestival,
        @JsonProperty("descripcion") String descripcion,
        @JsonProperty("servicios") List<String> servicios) {
}

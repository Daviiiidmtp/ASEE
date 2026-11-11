package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema Horario (igual que en el microservicio de Artistas, su propietario). */
public record Horario(
        @JsonProperty("id_horario") Integer idHorario,
        @JsonProperty("id_festival") Integer idFestival,
        @JsonProperty("id_espacio") Integer idEspacio,
        @JsonProperty("id_artista") Integer idArtista,
        @JsonProperty("stage") String stage,
        @JsonProperty("hora") String hora) {
}

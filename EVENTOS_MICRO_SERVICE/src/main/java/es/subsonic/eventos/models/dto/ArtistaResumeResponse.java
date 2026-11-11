package es.subsonic.eventos.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Esquema ArtistaResumeResponse. */
public record ArtistaResumeResponse(
        @JsonProperty("id_artista") Integer idArtista,
        @JsonProperty("nombre") String nombre) {
}

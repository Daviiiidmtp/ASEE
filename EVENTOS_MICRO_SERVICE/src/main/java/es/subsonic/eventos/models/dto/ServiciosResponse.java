package es.subsonic.eventos.models.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Respuesta de GET /festivales/{id_festival}/servicios. */
public record ServiciosResponse(@JsonProperty("servicios") List<String> servicios) {
}

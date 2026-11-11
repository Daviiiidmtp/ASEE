package es.subsonic.eventos.models.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Respuesta de GET /festivales/{id_festival}/horarios. */
public record HorariosResponse(@JsonProperty("horarios") List<Horario> horarios) {
}

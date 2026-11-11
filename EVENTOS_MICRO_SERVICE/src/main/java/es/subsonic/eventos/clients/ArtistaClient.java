package es.subsonic.eventos.clients;

import java.util.List;
import java.util.Optional;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.annotation.JsonProperty;

import es.subsonic.eventos.config.EventosProperties;
import es.subsonic.eventos.models.dto.ArtistaResumeResponse;
import es.subsonic.eventos.models.dto.Horario;
import es.subsonic.eventos.services.ErrorServicio;

/** Llamadas al microservicio de Artistas (propietario de artistas y horarios). */
@Component
public class ArtistaClient extends ClienteRemoto {

    /** Cuerpo de POST y PUT /horarios en Artistas (HorarioRequest). */
    public record HorarioArtistas(
            @JsonProperty("id_festival") Integer idFestival,
            @JsonProperty("id_espacio") Integer idEspacio,
            @JsonProperty("id_artista") Integer idArtista,
            @JsonProperty("stage") String stage,
            @JsonProperty("hora") String hora) {
    }

    public ArtistaClient(EventosProperties propiedades) {
        super("Artistas", propiedades.artistasUrl(), propiedades);
    }

    /** GET /horarios (todos los festivales). */
    public List<Horario> horarios() {
        return listarHorarios("/horarios");
    }

    /** GET /horarios?id_festival={id}. */
    public List<Horario> horariosDeFestival(int idFestival) {
        return listarHorarios("/horarios?id_festival=" + idFestival);
    }

    private List<Horario> listarHorarios(String ruta) {
        try {
            List<Horario> horarios = http.get().uri(ruta).retrieve()
                    .body(new ParameterizedTypeReference<List<Horario>>() { });
            return horarios == null ? List.of() : horarios;
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }

    /** GET /artistas/{id}; vacío si Artistas responde 404. */
    public Optional<ArtistaResumeResponse> artista(int idArtista) {
        try {
            return Optional.ofNullable(http.get().uri("/artistas/{id}", idArtista).retrieve()
                    .body(ArtistaResumeResponse.class));
        } catch (RestClientResponseException e) {
            if (es(e, 404)) {
                return Optional.empty();
            }
            throw noDisponible(e);
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }

    /** POST /horarios con el token del administrador. */
    public Horario crearHorario(String token, HorarioArtistas horario) {
        try {
            return http.post().uri("/horarios")
                    .header(HttpHeaders.AUTHORIZATION, bearer(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(horario)
                    .retrieve().body(Horario.class);
        } catch (RestClientResponseException e) {
            throw rechazo(e);
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }

    /** PUT /horarios/{id} con el token del administrador. */
    public Horario actualizarHorario(String token, int idHorario, HorarioArtistas horario) {
        try {
            return http.put().uri("/horarios/{id}", idHorario)
                    .header(HttpHeaders.AUTHORIZATION, bearer(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(horario)
                    .retrieve().body(Horario.class);
        } catch (RestClientResponseException e) {
            throw rechazo(e);
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }

    /** DELETE /horarios/{id} con el token del administrador. Un 404 se ignora (ya no existe). */
    public void eliminarHorario(String token, int idHorario) {
        try {
            http.delete().uri("/horarios/{id}", idHorario)
                    .header(HttpHeaders.AUTHORIZATION, bearer(token))
                    .retrieve().toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (!es(e, 404)) {
                throw rechazo(e);
            }
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }

    /** 400/404 de Artistas (horario no válido) -> 400; 401/403 -> 403; el resto -> 500. */
    private ErrorServicio rechazo(RestClientResponseException e) {
        if (es(e, 400, 404)) {
            return ErrorServicio.peticionInvalida("Horario rechazado por Artistas: "
                    + mensajeDe(e, "datos no válidos"));
        }
        if (es(e, 401, 403)) {
            return ErrorServicio.accesoDenegado("Artistas rechazó la autorización");
        }
        return noDisponible(e);
    }
}

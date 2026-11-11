package es.subsonic.eventos.clients;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.annotation.JsonProperty;

import es.subsonic.eventos.config.EventosProperties;
import es.subsonic.eventos.services.ErrorServicio;

/** Llamadas al microservicio de Espacios. */
@Component
public class EspaciosClient extends ClienteRemoto {

    /** Lo que Eventos usa de un Espacio. */
    public record EspacioRemoto(
            @JsonProperty("id") String id,
            @JsonProperty("tipo") String tipo,
            @JsonProperty("ubicacion") String ubicacion,
            @JsonProperty("descripcion") String descripcion,
            @JsonProperty("id_festival") Integer idFestival) {
    }

    /** Lo que Eventos usa de un Alquiler. */
    public record AlquilerRemoto(
            @JsonProperty("proveedor_id") String proveedorId,
            @JsonProperty("evento_id") Integer eventoId,
            @JsonProperty("negocio") String negocio,
            @JsonProperty("contacto") String contacto,
            @JsonProperty("estado") String estado) {
    }

    public EspaciosClient(EventosProperties propiedades) {
        super("Espacios", propiedades.espaciosUrl(), propiedades);
    }

    /** GET /espacios?id_festival={id}. */
    public List<EspacioRemoto> espaciosDeFestival(int idFestival) {
        try {
            List<EspacioRemoto> espacios = http.get().uri("/espacios?id_festival={id}", idFestival).retrieve()
                    .body(new ParameterizedTypeReference<List<EspacioRemoto>>() { });
            return espacios == null ? List.of() : espacios;
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }

    /** GET /espacios/{id}/servicios; vacío si el espacio ya no existe (404). */
    public List<String> serviciosDeEspacio(String idEspacio) {
        try {
            List<String> servicios = http.get().uri("/espacios/{id}/servicios", idEspacio).retrieve()
                    .body(new ParameterizedTypeReference<List<String>>() { });
            return servicios == null ? List.of() : servicios;
        } catch (RestClientResponseException e) {
            if (es(e, 404)) {
                return List.of();
            }
            throw noDisponible(e);
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }

    /** GET /espacios/{id}/alquileres con el token del solicitante. */
    public List<AlquilerRemoto> alquileresDeEspacio(String token, String idEspacio) {
        try {
            List<AlquilerRemoto> alquileres = http.get().uri("/espacios/{id}/alquileres", idEspacio)
                    .header(HttpHeaders.AUTHORIZATION, bearer(token))
                    .retrieve().body(new ParameterizedTypeReference<List<AlquilerRemoto>>() { });
            return alquileres == null ? List.of() : alquileres;
        } catch (RestClientResponseException e) {
            if (es(e, 404)) {
                return List.of();
            }
            if (es(e, 401)) {
                throw ErrorServicio.noAutorizado();
            }
            if (es(e, 403)) {
                throw ErrorServicio.accesoDenegado("Acceso denegado");
            }
            throw noDisponible(e);
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }
}

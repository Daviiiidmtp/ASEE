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

/** Llamadas al microservicio de Usuario. */
@Component
public class UsuarioClient extends ClienteRemoto {

    /** Lo que Eventos usa de GET /users. */
    public record UsuarioRemoto(
            @JsonProperty("id") String id,
            @JsonProperty("nombre") String nombre,
            @JsonProperty("apellidos") String apellidos,
            @JsonProperty("email") String email,
            @JsonProperty("rol") String rol) {
    }

    /** Lo que Eventos usa de GET /users/proveedores. */
    public record ProveedorRemoto(
            @JsonProperty("id") String id,
            @JsonProperty("nombre") String nombre,
            @JsonProperty("email") String email) {
    }

    public UsuarioClient(EventosProperties propiedades) {
        super("Usuario", propiedades.usuarioUrl(), propiedades);
    }

    /**
     * GET /users con el token del cliente.
     *
     * @throws ErrorServicio 401 si Usuario no reconoce el token, 403 si la cuenta está desactivada
     */
    public UsuarioRemoto usuarioDelToken(String token) {
        try {
            UsuarioRemoto usuario = http.get().uri("/users")
                    .header(HttpHeaders.AUTHORIZATION, bearer(token))
                    .retrieve().body(UsuarioRemoto.class);
            if (usuario == null) {
                throw noDisponible(null);
            }
            return usuario;
        } catch (RestClientResponseException e) {
            if (es(e, 401, 404)) {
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

    /** GET /users/proveedores (solo administradores) con el token del solicitante. */
    public List<ProveedorRemoto> proveedores(String token) {
        try {
            List<ProveedorRemoto> proveedores = http.get().uri("/users/proveedores")
                    .header(HttpHeaders.AUTHORIZATION, bearer(token))
                    .retrieve().body(new ParameterizedTypeReference<List<ProveedorRemoto>>() { });
            return proveedores == null ? List.of() : proveedores;
        } catch (RestClientResponseException e) {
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

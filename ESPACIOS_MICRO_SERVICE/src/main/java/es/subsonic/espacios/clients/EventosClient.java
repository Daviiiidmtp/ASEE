package es.subsonic.espacios.clients;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import es.subsonic.espacios.config.EspaciosProperties;

/** Llamadas al microservicio de Eventos (propietario de los festivales). */
@Component
public class EventosClient extends ClienteRemoto {

    public EventosClient(EspaciosProperties propiedades) {
        super("Eventos", propiedades.eventosUrl(), propiedades);
    }

    /** GET /festivales/{id_festival}: true si existe, false si Eventos responde 404. */
    public boolean existeFestival(int idFestival) {
        try {
            http.get().uri("/festivales/{id}", idFestival).retrieve().toBodilessEntity();
            return true;
        } catch (RestClientResponseException e) {
            if (es(e, 404)) {
                return false;
            }
            throw noDisponible(e);
        } catch (RestClientException e) {
            throw noDisponible(e);
        }
    }
}

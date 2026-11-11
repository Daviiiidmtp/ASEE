package es.subsonic.espacios.clients;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import es.subsonic.espacios.config.EspaciosProperties;

/** Base de los clientes HTTP: URL configurable, tiempo de espera y lectura del {"mensaje"} de error. */
abstract class ClienteRemoto {

    private final String nombre;
    private final String urlBase;
    protected final RestClient http;

    protected ClienteRemoto(String nombre, String urlBase, EspaciosProperties propiedades) {
        this.nombre = nombre;
        this.urlBase = EspaciosProperties.tieneValor(urlBase) ? urlBase.replaceAll("/+$", "") : null;
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        Duration espera = Duration.ofMillis(propiedades.timeoutMs() == null ? 3000 : propiedades.timeoutMs());
        fabrica.setConnectTimeout(espera);
        fabrica.setReadTimeout(espera);
        this.http = RestClient.builder()
                .baseUrl(this.urlBase == null ? "http://no-configurado" : this.urlBase)
                // Con buffer se envía Content-Length en vez de un cuerpo "chunked", que
                // algunos servidores (Connexion en Artistas) leen como vacío
                .requestFactory(new BufferingClientHttpRequestFactory(fabrica))
                .build();
    }

    /** True si la URL del microservicio está en la configuración. */
    public boolean configurado() {
        return urlBase != null;
    }

    protected ServicioNoDisponibleException noDisponible(Throwable causa) {
        return new ServicioNoDisponibleException(nombre, causa);
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }

    protected static boolean es(RestClientResponseException error, int... codigos) {
        HttpStatusCode estado = error.getStatusCode();
        for (int codigo : codigos) {
            if (estado.value() == codigo) {
                return true;
            }
        }
        return false;
    }

    /** El "mensaje" del cuerpo de error del otro microservicio, si lo trae. */
    protected static String mensajeDe(RestClientResponseException error, String porDefecto) {
        try {
            Map<?, ?> cuerpo = error.getResponseBodyAs(Map.class);
            Object mensaje = cuerpo == null ? null : cuerpo.get("mensaje");
            return mensaje == null ? porDefecto : mensaje.toString();
        } catch (RuntimeException e) {
            return porDefecto;
        }
    }
}

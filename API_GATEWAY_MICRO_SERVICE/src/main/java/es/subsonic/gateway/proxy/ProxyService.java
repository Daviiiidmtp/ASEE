package es.subsonic.gateway.proxy;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.util.Collections;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import es.subsonic.gateway.config.GatewayProperties;
import es.subsonic.gateway.errors.GatewayException;
import es.subsonic.gateway.routing.Enrutador;
import es.subsonic.gateway.routing.Enrutador.Destino;
import jakarta.servlet.http.HttpServletRequest;

/** Reenvía la petición al microservicio que corresponde y devuelve su respuesta tal cual. */
@Service
public class ProxyService {

    private static final Logger log = LoggerFactory.getLogger(ProxyService.class);

    private static final Set<String> CABECERAS_PETICION_EXCLUIDAS = Set.of(
            "host", "connection", "content-length", "transfer-encoding", "keep-alive", "upgrade",
            "proxy-connection", "te", "trailer", "expect", "http2-settings",
            "x-forwarded-for", "x-forwarded-proto", "x-forwarded-host");

    private static final Set<String> CABECERAS_RESPUESTA_EXCLUIDAS = Set.of(
            "connection", "content-length", "transfer-encoding", "keep-alive", "upgrade",
            "proxy-connection", "te", "trailer", "server", "x-powered-by", "date");

    private final Enrutador enrutador;
    private final GatewayProperties propiedades;
    private final HttpClient cliente;

    public ProxyService(Enrutador enrutador, GatewayProperties propiedades) {
        this.enrutador = enrutador;
        this.propiedades = propiedades;
        this.cliente = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(propiedades.timeoutConexion())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public ResponseEntity<byte[]> reenviar(HttpServletRequest peticion) throws IOException {
        String ruta = peticion.getRequestURI();
        Destino destino = enrutador.resolver(ruta).orElseThrow(
                () -> new GatewayException(HttpStatus.NOT_FOUND, "Ruta no encontrada en el API Gateway"));

        String consulta = peticion.getQueryString();
        URI uri = URI.create(destino.url() + ruta + (consulta != null ? "?" + consulta : ""));

        HttpRequest.Builder constructor = HttpRequest.newBuilder(uri)
                .timeout(propiedades.timeoutRespuesta())
                .method(peticion.getMethod(), cuerpo(peticion));
        copiarCabeceras(peticion, constructor);

        long inicio = System.nanoTime();
        HttpResponse<byte[]> respuesta = enviar(constructor.build(), destino);
        long milisegundos = (System.nanoTime() - inicio) / 1_000_000;
        log.info("{} {} -> {} [{}] {} ms", peticion.getMethod(), ruta, destino.servicio(),
                respuesta.statusCode(), milisegundos);

        HttpHeaders cabeceras = new HttpHeaders();
        respuesta.headers().map().forEach((nombre, valores) -> {
            String clave = nombre.toLowerCase();
            if (!CABECERAS_RESPUESTA_EXCLUIDAS.contains(clave) && !clave.startsWith("access-control-")
                    && !clave.startsWith(":")) {
                cabeceras.addAll(nombre, valores);
            }
        });
        return ResponseEntity.status(respuesta.statusCode()).headers(cabeceras).body(respuesta.body());
    }

    private HttpRequest.BodyPublisher cuerpo(HttpServletRequest peticion) throws IOException {
        long maximo = propiedades.tamanoMaximoCuerpo();
        if (peticion.getContentLengthLong() > maximo) {
            throw new GatewayException(HttpStatus.PAYLOAD_TOO_LARGE, "El cuerpo de la petición es demasiado grande");
        }
        byte[] datos = peticion.getInputStream().readNBytes((int) Math.min(maximo + 1, Integer.MAX_VALUE));
        if (datos.length > maximo) {
            throw new GatewayException(HttpStatus.PAYLOAD_TOO_LARGE, "El cuerpo de la petición es demasiado grande");
        }
        return datos.length == 0 ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(datos);
    }

    private void copiarCabeceras(HttpServletRequest peticion, HttpRequest.Builder constructor) {
        for (String nombre : Collections.list(peticion.getHeaderNames())) {
            if (CABECERAS_PETICION_EXCLUIDAS.contains(nombre.toLowerCase())) {
                continue;
            }
            for (String valor : Collections.list(peticion.getHeaders(nombre))) {
                constructor.header(nombre, valor);
            }
        }
        String ipCliente = peticion.getRemoteAddr();
        String anteriores = peticion.getHeader("X-Forwarded-For");
        constructor.header("X-Forwarded-For", anteriores == null ? ipCliente : anteriores + ", " + ipCliente);
        constructor.header("X-Forwarded-Proto", peticion.getScheme());
        String host = peticion.getHeader("Host");
        if (host != null) {
            constructor.header("X-Forwarded-Host", host);
        }
    }

    private HttpResponse<byte[]> enviar(HttpRequest peticion, Destino destino) {
        try {
            return cliente.send(peticion, HttpResponse.BodyHandlers.ofByteArray());
        } catch (HttpConnectTimeoutException e) {
            throw noDisponible(destino);
        } catch (HttpTimeoutException e) {
            log.warn("{} no ha respondido a tiempo: {}", destino.servicio(), peticion.uri());
            throw new GatewayException(HttpStatus.GATEWAY_TIMEOUT,
                    "El microservicio de " + destino.servicio() + " no ha respondido a tiempo");
        } catch (IOException e) {
            throw noDisponible(destino);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw noDisponible(destino);
        }
    }

    private GatewayException noDisponible(Destino destino) {
        log.warn("{} no disponible en {}", destino.servicio(), destino.url());
        return new GatewayException(HttpStatus.SERVICE_UNAVAILABLE,
                "El microservicio de " + destino.servicio() + " no está disponible");
    }
}

package es.subsonic.gateway.config;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración del gateway (prefijo "gateway" en application.properties).
 *
 * @param servicios          microservicios destino: URL base y prefijos de ruta que atiende cada uno.
 * @param timeoutConexion    tiempo máximo para conectar con un microservicio.
 * @param timeoutRespuesta   tiempo máximo para recibir su respuesta.
 * @param tamanoMaximoCuerpo tamaño máximo del cuerpo de una petición, en bytes.
 * @param limite             límite de peticiones por IP.
 * @param corsOrigenes       orígenes del frontend autorizados (CORS).
 */
@ConfigurationProperties(prefix = "gateway")
public record GatewayProperties(
        Map<String, Servicio> servicios,
        Duration timeoutConexion,
        Duration timeoutRespuesta,
        long tamanoMaximoCuerpo,
        LimitePeticiones limite,
        List<String> corsOrigenes) {

    public record Servicio(String url, List<String> prefijos) {
    }

    public record LimitePeticiones(boolean activo, int peticionesPorSegundo, int rafaga) {
    }
}

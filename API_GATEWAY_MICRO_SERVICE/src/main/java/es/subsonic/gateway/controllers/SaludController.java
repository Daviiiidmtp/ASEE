package es.subsonic.gateway.controllers;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import es.subsonic.gateway.config.GatewayProperties;

/** Estado del gateway y de los microservicios a los que redirige. */
@RestController
public class SaludController {

    private final GatewayProperties propiedades;
    private final HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();

    public SaludController(GatewayProperties propiedades) {
        this.propiedades = propiedades;
    }

    @GetMapping("/health")
    public Map<String, String> salud() {
        return Map.of("estado", "ok", "servicio", "api-gateway");
    }

    @GetMapping("/health/servicios")
    public Map<String, Object> servicios() {
        Map<String, CompletableFuture<String>> comprobaciones = new LinkedHashMap<>();
        propiedades.servicios().forEach((nombre, servicio) -> {
            HttpRequest peticion = HttpRequest.newBuilder(URI.create(servicio.url()))
                    .timeout(Duration.ofSeconds(3)).GET().build();
            comprobaciones.put(nombre, cliente.sendAsync(peticion, HttpResponse.BodyHandlers.discarding())
                    .thenApply(r -> "disponible")
                    .exceptionally(e -> "no disponible"));
        });

        Map<String, Object> resultado = new LinkedHashMap<>();
        comprobaciones.forEach((nombre, futuro) -> {
            GatewayProperties.Servicio servicio = propiedades.servicios().get(nombre);
            List<String> rutas = servicio.prefijos().stream().map(p -> "/api/" + p.trim()).toList();
            resultado.put(nombre, Map.of("url", servicio.url(), "rutas", rutas, "estado", futuro.join()));
        });
        return resultado;
    }
}

package es.subsonic.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

class LimitePeticionesTest {

    private static ServicioSimulado artista;
    private static ConfigurableApplicationContext gateway;
    private static String base;

    @BeforeAll
    static void arrancar() throws Exception {
        artista = new ServicioSimulado("artista");
        gateway = SpringApplication.run(GatewayApplication.class,
                "--server.port=0", "--server.address=127.0.0.1",
                "--gateway.servicios.artista.url=" + artista.url(),
                "--gateway.limite.activo=true",
                "--gateway.limite.peticiones-por-segundo=1",
                "--gateway.limite.rafaga=5");
        base = "http://127.0.0.1:" + gateway.getEnvironment().getProperty("local.server.port");
    }

    @AfterAll
    static void parar() {
        if (gateway != null) {
            gateway.close();
        }
        artista.parar();
    }

    @Test
    void superadoElLimiteDevuelve429() throws Exception {
        HttpClient http = HttpClient.newHttpClient();
        int aceptadas = 0;
        int rechazadas = 0;
        String retryAfter = "";
        for (int i = 0; i < 10; i++) {
            HttpResponse<String> respuesta = http.send(
                    HttpRequest.newBuilder(URI.create(base + "/api/artistas")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() == 429) {
                rechazadas++;
                retryAfter = respuesta.headers().firstValue("Retry-After").orElse("");
                assertTrue(respuesta.body().contains("Demasiadas peticiones"));
            } else {
                aceptadas++;
            }
        }
        assertTrue(aceptadas >= 5 && aceptadas <= 6, "aceptadas = " + aceptadas);
        assertTrue(rechazadas >= 4, "rechazadas = " + rechazadas);
        assertEquals("1", retryAfter);
    }

    @Test
    void elLimiteNoAfectaALaSalud() throws Exception {
        HttpClient http = HttpClient.newHttpClient();
        for (int i = 0; i < 20; i++) {
            assertEquals(200, http.send(HttpRequest.newBuilder(URI.create(base + "/health")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()).statusCode());
        }
    }
}

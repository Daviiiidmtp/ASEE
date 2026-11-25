package es.subsonic.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/** Arranca el gateway real delante de seis microservicios simulados y comprueba el enrutado y los errores. */
class GatewayIntegracionTest {

    private static final String ORIGEN = "http://localhost:5173";
    private static final Map<String, ServicioSimulado> SERVICIOS = new LinkedHashMap<>();
    private static ConfigurableApplicationContext gateway;
    private static String base;
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @BeforeAll
    static void arrancar() throws Exception {
        for (String nombre : List.of("artista", "usuario", "espacios", "eventos", "productos", "utilidades")) {
            SERVICIOS.put(nombre, new ServicioSimulado(nombre));
        }
        List<String> argumentos = new ArrayList<>(List.of(
                "--server.port=0", "--server.address=127.0.0.1",
                "--gateway.limite.activo=false",
                "--gateway.cors-origenes=" + ORIGEN,
                "--gateway.servicios.caido.url=http://127.0.0.1:1",
                "--gateway.servicios.caido.prefijos=caido"));
        SERVICIOS.forEach((nombre, servicio) -> argumentos.add("--gateway.servicios." + nombre + ".url=" + servicio.url()));
        gateway = SpringApplication.run(GatewayApplication.class, argumentos.toArray(String[]::new));
        base = "http://127.0.0.1:" + gateway.getEnvironment().getProperty("local.server.port");
    }

    @AfterAll
    static void parar() {
        if (gateway != null) {
            gateway.close();
        }
        SERVICIOS.values().forEach(ServicioSimulado::parar);
    }

    private static HttpResponse<String> get(String ruta, String... cabeceras) throws Exception {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(base + ruta)).GET();
        for (int i = 0; i < cabeceras.length; i += 2) {
            peticion.header(cabeceras[i], cabeceras[i + 1]);
        }
        return HTTP.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void enrutaCadaPrefijoAlMicroservicioCorrecto() throws Exception {
        Map<String, String> casos = new LinkedHashMap<>();
        casos.put("/api/artistas", "artista");
        casos.put("/api/canciones/3", "artista");
        casos.put("/api/horarios", "artista");
        casos.put("/api/users/proveedores", "usuario");
        casos.put("/api/espacios/2/alquileres", "espacios");
        casos.put("/api/proveedores/7/alquileres", "espacios");
        casos.put("/api/festivales/1", "eventos");
        casos.put("/api/pases", "eventos");
        casos.put("/api/entradas", "eventos");
        casos.put("/api/productos/4", "productos");
        casos.put("/api/merchandising", "productos");
        casos.put("/api/carrito/items", "productos");
        casos.put("/api/estadisticas/festivales", "utilidades");
        casos.put("/api/soporte/1", "utilidades");
        for (Map.Entry<String, String> caso : casos.entrySet()) {
            HttpResponse<String> respuesta = get(caso.getKey());
            assertEquals(200, respuesta.statusCode(), caso.getKey());
            assertTrue(respuesta.body().contains("\"servicio\":\"" + caso.getValue() + "\""), caso.getKey());
            assertTrue(respuesta.body().contains("\"ruta\":\"" + caso.getKey() + "\""), caso.getKey());
        }
    }

    @Test
    void conservaQueryCabecerasYCabecerasDeRespuesta() throws Exception {
        HttpResponse<String> respuesta = get("/api/horarios?id_festival=1&id_artista=2", "Authorization", "Bearer token-1");
        assertTrue(respuesta.body().contains("\"ruta\":\"/api/horarios?id_festival=1&id_artista=2\""));
        assertTrue(respuesta.body().contains("\"auth\":\"Bearer token-1\""));
        assertTrue(respuesta.body().contains("\"xff\":\"127.0.0.1\""));
        assertEquals("artista", respuesta.headers().firstValue("X-Servicio").orElse(""));
        assertEquals("application/json", respuesta.headers().firstValue("Content-Type").orElse(""));
    }

    @Test
    void reenviaMetodoYCuerpo() throws Exception {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(base + "/api/soporte"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"mensaje\":\"hola\"}")).build();
        HttpResponse<String> respuesta = HTTP.send(peticion, HttpResponse.BodyHandlers.ofString());
        assertTrue(respuesta.body().contains("\"metodo\":\"POST\""));
        assertTrue(respuesta.body().contains("\"cuerpo\":\"{'mensaje':'hola'}\""));

        HttpRequest borrar = HttpRequest.newBuilder(URI.create(base + "/api/artistas/9")).DELETE().build();
        assertTrue(HTTP.send(borrar, HttpResponse.BodyHandlers.ofString()).body().contains("\"metodo\":\"DELETE\""));
    }

    @Test
    void respetaElCodigoDeErrorDelMicroservicio() throws Exception {
        assertEquals(404, get("/api/productos/no-existe").statusCode());
    }

    @Test
    void rutaDesconocidaDevuelve404() throws Exception {
        HttpResponse<String> respuesta = get("/api/inventada");
        assertEquals(404, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Ruta no encontrada en el API Gateway"));
        assertEquals(404, get("/fuera-de-api").statusCode());
    }

    @Test
    void microservicioCaidoDevuelve503ConSuNombre() throws Exception {
        HttpResponse<String> respuesta = get("/api/caido/1");
        assertEquals(503, respuesta.statusCode());
        assertTrue(respuesta.body().contains("El microservicio de caido no está disponible"));
    }

    @Test
    void corsCentralizadoSinCabecerasDuplicadas() throws Exception {
        HttpRequest preflight = HttpRequest.newBuilder(URI.create(base + "/api/soporte"))
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .header("Origin", ORIGEN)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "authorization,content-type").build();
        HttpResponse<String> respuesta = HTTP.send(preflight, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, respuesta.statusCode());
        assertEquals(ORIGEN, respuesta.headers().firstValue("Access-Control-Allow-Origin").orElse(""));

        HttpResponse<String> normal = get("/api/artistas", "Origin", ORIGEN);
        assertEquals(List.of(ORIGEN), normal.headers().allValues("Access-Control-Allow-Origin"));

        HttpResponse<String> otroOrigen = get("/api/artistas", "Origin", "http://malicioso.com");
        assertEquals(403, otroOrigen.statusCode());
    }

    @Test
    void anadeCabecerasDeSeguridad() throws Exception {
        HttpResponse<String> respuesta = get("/api/artistas");
        assertEquals("nosniff", respuesta.headers().firstValue("X-Content-Type-Options").orElse(""));
        assertEquals("DENY", respuesta.headers().firstValue("X-Frame-Options").orElse(""));
    }

    @Test
    void saludDelGatewayYDeLosServicios() throws Exception {
        assertTrue(get("/health").body().contains("\"estado\":\"ok\""));
        String servicios = get("/health/servicios").body();
        assertTrue(servicios.contains("\"artista\""));
        assertTrue(servicios.contains("\"estado\":\"disponible\""));
        assertTrue(servicios.contains("\"estado\":\"no disponible\""));
        assertFalse(servicios.isBlank());
    }
}

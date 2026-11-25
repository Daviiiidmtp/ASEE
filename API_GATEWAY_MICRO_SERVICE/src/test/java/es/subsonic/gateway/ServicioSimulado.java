package es.subsonic.gateway;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/** Microservicio falso para los tests: responde con un JSON que describe la petición recibida. */
final class ServicioSimulado {

    private final String nombre;
    private final HttpServer servidor;

    ServicioSimulado(String nombre) throws IOException {
        this.nombre = nombre;
        this.servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        this.servidor.createContext("/", this::responder);
        this.servidor.start();
    }

    String url() {
        return "http://127.0.0.1:" + servidor.getAddress().getPort();
    }

    void parar() {
        servidor.stop(0);
    }

    private void responder(HttpExchange intercambio) throws IOException {
        String ruta = intercambio.getRequestURI().toString();
        String cuerpoRecibido = new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        int estado = ruta.contains("/no-existe") ? 404 : 200;
        String json = "{\"servicio\":\"" + nombre + "\""
                + ",\"metodo\":\"" + intercambio.getRequestMethod() + "\""
                + ",\"ruta\":\"" + ruta + "\""
                + ",\"auth\":\"" + intercambio.getRequestHeaders().getFirst("Authorization") + "\""
                + ",\"xff\":\"" + intercambio.getRequestHeaders().getFirst("X-Forwarded-For") + "\""
                + ",\"cuerpo\":\"" + cuerpoRecibido.replace("\"", "'") + "\"}";
        byte[] datos = json.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().add("Content-Type", "application/json");
        intercambio.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        intercambio.getResponseHeaders().add("X-Servicio", nombre);
        intercambio.sendResponseHeaders(estado, datos.length);
        try (OutputStream salida = intercambio.getResponseBody()) {
            salida.write(datos);
        }
    }
}

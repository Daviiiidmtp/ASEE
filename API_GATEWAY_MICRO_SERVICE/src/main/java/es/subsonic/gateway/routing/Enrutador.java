package es.subsonic.gateway.routing;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import es.subsonic.gateway.config.GatewayProperties;

/**
 * Decide a qué microservicio va cada petición según el primer segmento de la ruta:
 * /api/festivales/3 -> prefijo "festivales" -> Eventos.
 */
@Component
public class Enrutador {

    private static final String RAIZ = "/api/";

    private final Map<String, Destino> porPrefijo = new LinkedHashMap<>();

    public Enrutador(GatewayProperties propiedades) {
        propiedades.servicios().forEach((nombre, servicio) -> {
            String url = normalizarUrl(servicio.url());
            for (String prefijo : servicio.prefijos()) {
                String clave = prefijo.trim().toLowerCase();
                Destino anterior = porPrefijo.put(clave, new Destino(nombre, url));
                if (anterior != null) {
                    throw new IllegalStateException("El prefijo /api/" + clave + " está asignado a "
                            + anterior.servicio() + " y a " + nombre);
                }
            }
        });
    }

    public Optional<Destino> resolver(String ruta) {
        if (ruta == null || !ruta.startsWith(RAIZ)) {
            return Optional.empty();
        }
        String resto = ruta.substring(RAIZ.length());
        int barra = resto.indexOf('/');
        String prefijo = (barra >= 0 ? resto.substring(0, barra) : resto).toLowerCase();
        return Optional.ofNullable(porPrefijo.get(prefijo));
    }

    public Map<String, Destino> rutas() {
        return Collections.unmodifiableMap(porPrefijo);
    }

    /** Quita la barra final y un "/api" final, porque el gateway reenvía la ruta completa (que ya empieza por /api). */
    static String normalizarUrl(String url) {
        String resultado = url.trim();
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        if (resultado.endsWith("/api")) {
            resultado = resultado.substring(0, resultado.length() - 4);
        }
        return resultado;
    }

    public record Destino(String servicio, String url) {
    }
}

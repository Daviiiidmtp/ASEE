package es.subsonic.gateway.filters;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import es.subsonic.gateway.config.GatewayProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Limita el número de peticiones por IP (algoritmo de cubo de fichas):
 * cada IP puede hacer una ráfaga de "rafaga" peticiones y después "peticionesPorSegundo" por segundo.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class LimitePeticionesFilter extends OncePerRequestFilter {

    private final GatewayProperties.LimitePeticiones limite;
    private final ConcurrentHashMap<String, Cubo> cubos = new ConcurrentHashMap<>();

    public LimitePeticionesFilter(GatewayProperties propiedades) {
        this.limite = propiedades.limite();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        if (!limite.activo() || !peticion.getRequestURI().startsWith("/api/")) {
            cadena.doFilter(peticion, respuesta);
            return;
        }
        Cubo cubo = cubos.computeIfAbsent(peticion.getRemoteAddr(), ip -> new Cubo(limite.rafaga()));
        if (!cubo.consumir(limite.peticionesPorSegundo(), limite.rafaga())) {
            respuesta.setStatus(429);
            respuesta.setHeader("Retry-After", "1");
            respuesta.setContentType("application/json");
            respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
            respuesta.getWriter().write("{\"mensaje\":\"Demasiadas peticiones, inténtalo de nuevo en unos segundos\"}");
            return;
        }
        cadena.doFilter(peticion, respuesta);
    }

    static final class Cubo {
        private double fichas;
        private long ultimaRecarga = System.nanoTime();

        Cubo(int fichasIniciales) {
            this.fichas = fichasIniciales;
        }

        synchronized boolean consumir(int porSegundo, int maximo) {
            long ahora = System.nanoTime();
            fichas = Math.min(maximo, fichas + (ahora - ultimaRecarga) / 1_000_000_000.0 * porSegundo);
            ultimaRecarga = ahora;
            if (fichas >= 1) {
                fichas -= 1;
                return true;
            }
            return false;
        }
    }
}

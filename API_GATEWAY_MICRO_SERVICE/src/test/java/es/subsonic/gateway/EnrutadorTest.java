package es.subsonic.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import es.subsonic.gateway.config.GatewayProperties;
import es.subsonic.gateway.config.GatewayProperties.Servicio;
import es.subsonic.gateway.routing.Enrutador;

class EnrutadorTest {

    private static GatewayProperties propiedades(Map<String, Servicio> servicios) {
        return new GatewayProperties(servicios, Duration.ofSeconds(1), Duration.ofSeconds(1), 1024,
                new GatewayProperties.LimitePeticiones(false, 10, 10), List.of("http://localhost:5173"));
    }

    private static Enrutador enrutadorBasico() {
        Map<String, Servicio> servicios = new LinkedHashMap<>();
        servicios.put("artista", new Servicio("http://artista:8080", List.of("artistas", "horarios")));
        servicios.put("eventos", new Servicio("http://eventos:8083/api/", List.of("festivales")));
        return new Enrutador(propiedades(servicios));
    }

    @Test
    void resuelvePorElPrimerSegmentoDeLaRuta() {
        Enrutador enrutador = enrutadorBasico();
        assertEquals("artista", enrutador.resolver("/api/artistas").orElseThrow().servicio());
        assertEquals("artista", enrutador.resolver("/api/horarios/5").orElseThrow().servicio());
        assertEquals("eventos", enrutador.resolver("/api/festivales/1/pases").orElseThrow().servicio());
    }

    @Test
    void quitaApiYBarraFinalDeLaUrlBase() {
        assertEquals("http://eventos:8083", enrutadorBasico().resolver("/api/festivales").orElseThrow().url());
    }

    @Test
    void noResuelveRutasDesconocidasNiFueraDeApi() {
        Enrutador enrutador = enrutadorBasico();
        assertFalse(enrutador.resolver("/api/noexiste").isPresent());
        assertFalse(enrutador.resolver("/api/artistasX").isPresent());
        assertFalse(enrutador.resolver("/artistas").isPresent());
        assertFalse(enrutador.resolver("/api").isPresent());
    }

    @Test
    void rechazaUnPrefijoAsignadoADosServicios() {
        Map<String, Servicio> servicios = new LinkedHashMap<>();
        servicios.put("a", new Servicio("http://a", List.of("comun")));
        servicios.put("b", new Servicio("http://b", List.of("comun")));
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new Enrutador(propiedades(servicios)));
        assertTrue(error.getMessage().contains("comun"));
    }
}

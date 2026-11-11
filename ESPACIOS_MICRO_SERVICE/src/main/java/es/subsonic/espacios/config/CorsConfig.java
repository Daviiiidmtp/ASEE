package es.subsonic.espacios.config;

import java.util.Arrays;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Permite que el frontend (otro origen, p. ej. http://localhost:5173) llame a la API. */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final EspaciosProperties propiedades;

    public CorsConfig(EspaciosProperties propiedades) {
        this.propiedades = propiedades;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origenes = Arrays.stream(String.valueOf(propiedades.corsOrigins()).split(","))
                .map(String::trim)
                .filter(origen -> !origen.isEmpty())
                .toArray(String[]::new);
        registry.addMapping("/api/**")
                .allowedOrigins(origenes)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}

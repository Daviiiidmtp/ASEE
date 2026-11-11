package es.subsonic.espacios.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración del microservicio (application.properties, que a su vez lee el .env).
 *
 * @param databaseUrl      URL JDBC de una base de datos externa (PostgreSQL). Vacía = H2.
 * @param databaseUser     usuario de la base de datos externa.
 * @param databasePassword contraseña de la base de datos externa.
 * @param h2Url            URL JDBC de H2 que se usa cuando databaseUrl está vacía.
 * @param usuarioUrl       URL base del microservicio de Usuario (p. ej. http://localhost:8081/api).
 * @param eventosUrl       URL base del microservicio de Eventos.
 * @param adminToken       token fijo de administrador, solo para desarrollo.
 * @param corsOrigins      orígenes del frontend permitidos, separados por comas.
 * @param timeoutMs        milisegundos de espera en las llamadas a otros microservicios.
 */
@ConfigurationProperties(prefix = "espacios")
public record EspaciosProperties(
        String databaseUrl,
        String databaseUser,
        String databasePassword,
        String h2Url,
        String usuarioUrl,
        String eventosUrl,
        String adminToken,
        String corsOrigins,
        Integer timeoutMs) {

    public static boolean tieneValor(String valor) {
        return valor != null && !valor.isBlank();
    }
}

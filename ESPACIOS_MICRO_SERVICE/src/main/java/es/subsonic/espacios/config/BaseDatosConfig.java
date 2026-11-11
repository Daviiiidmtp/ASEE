package es.subsonic.espacios.config;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Elige la base de datos: si ESPACIOS_DATABASE_URL tiene valor se usa esa (PostgreSQL);
 * si está vacía o no existe, se usa H2 en un archivo local.
 */
@Configuration
public class BaseDatosConfig {

    private static final Logger log = LoggerFactory.getLogger(BaseDatosConfig.class);

    @Bean
    public DataSource dataSource(EspaciosProperties propiedades) {
        if (EspaciosProperties.tieneValor(propiedades.databaseUrl())) {
            log.info("Base de datos externa: {}", sinCredenciales(propiedades.databaseUrl()));
            return DataSourceBuilder.create()
                    .url(propiedades.databaseUrl())
                    .username(propiedades.databaseUser())
                    .password(propiedades.databasePassword())
                    .build();
        }
        log.info("Base de datos H2: {}", propiedades.h2Url());
        return DataSourceBuilder.create()
                .url(propiedades.h2Url())
                .username("sa")
                .password("")
                .build();
    }

    private static String sinCredenciales(String url) {
        return url.replaceAll("(?i)(password=)[^&;]*", "$1***");
    }
}

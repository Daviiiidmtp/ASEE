package org.openapitools.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SpringDocConfiguration {

    @Bean(name = "org.openapitools.configuration.SpringDocConfiguration.apiInfo")
    OpenAPI apiInfo() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("Microservicio de Gestión de Espacios")
                                .description("API del microservicio de Espacios, propietario de los espacios físicos, sus servicios de instalación y las solicitudes de alquiler. Cuando una operación necesita datos propiedad de otro dominio, Espacios se comunica con el microservicio responsable mediante una llamada síncrona de consulta o comando. Los límites documentados son Usuario (usuarios y proveedores) y Eventos (festivales). ")
                                .version("1.0.0")
                )
                .components(
                        new Components()
                                .addSecuritySchemes("HTTPBearer", new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                )
                )
        ;
    }
}
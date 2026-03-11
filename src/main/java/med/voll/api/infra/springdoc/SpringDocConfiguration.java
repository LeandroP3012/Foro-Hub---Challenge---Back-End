package med.voll.api.infra.springdoc;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfiguration {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
        .info(new Info()
        .title("ForoHub API")
        .description("API REST para gestión de tópicos con autenticación JWT. " +
            "Incluye login, CRUD de tópicos, validaciones de negocio y control de acceso.")
        .version("v1")
        .contact(new Contact()
            .name("Equipo ForoHub")
            .url("https://www.aluracursos.com/")
            .email("soporte@forohub.local"))
        .license(new License()
            .name("Uso académico")
            .url("https://www.aluracursos.com/")))
        .addServersItem(new Server().url("http://localhost:8080").description("Servidor local"))
            .components(new Components()
            .addSecuritySchemes("bearer-key",
            new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}

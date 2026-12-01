package me.sectiontn.TP_SOA.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Documentation OpenAPI affichée par Swagger UI sur /swagger-ui.html.
 */
@Configuration
public class OpenApiConfig {

    public static final String BASIC_AUTH = "basicAuth";
    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    OpenAPI tpSoaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("TP-SOA - API de gestion des étudiants")
                        .version("1.0")
                        .description("""
                                CRUD des étudiants sécurisé par JWT.

                                1. Authorize > basicAuth avec les identifiants de app.security (application.yml), puis POST /api/auth/login.
                                2. Copier le token, puis Authorize > bearerAuth avec ce token.
                                3. Les GET sont publics. POST, PUT et DELETE exigent le jeton (valable 3 minutes).""")
                        .contact(new Contact().name("Rayen Sbai")))
                .components(new Components()
                        .addSecuritySchemes(BASIC_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic"))
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}

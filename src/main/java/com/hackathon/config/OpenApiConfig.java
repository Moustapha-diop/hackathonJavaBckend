package com.hackathon.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springdoc.webmvc.ui.SwaggerConfig;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Integration de Swagger / OpenAPI 3 via springdoc-openapi, EN DEHORS de Spring Boot.
 *
 * Spring Boot fournit normalement cette configuration automatiquement
 * (auto-configuration). En Spring Core MVC pur, il faut importer "a la main"
 * les classes de configuration internes de springdoc, comme documente ici :
 * https://github.com/springdoc/springdoc-openapi/issues/2343
 *
 * Une fois l'application deployee, la documentation est disponible sur :
 * - JSON  : /api-docs (voir application.properties -> springdoc.api-docs.path)
 * - UI    : /swagger-ui/index.html
 */
@Configuration
@ComponentScan(basePackages = "org.springdoc")
@Import({
        SpringDocConfiguration.class,
        SpringDocWebMvcConfiguration.class,
        SwaggerConfig.class,
        SwaggerUiConfigProperties.class,
        SwaggerUiOAuthProperties.class,
        JacksonAutoConfiguration.class
})
public class OpenApiConfig {

    @Bean
    public OpenAPI hackathonOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hackathon Platform API")
                        .description("API REST de la plateforme de gestion de Hackathon "
                                + "(inscription, equipes, projets, evaluation jury, classement). "
                                + "Backend Spring Core MVC (sans Spring Boot) avec authentification JWT.")
                        .version("1.0.0")
                        .contact(new Contact().name("Equipe Hackathon Platform")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .name("bearerAuth")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Coller ici le token JWT recu via POST /api/auth/login "
                                                + "(sans le prefixe 'Bearer ', il est ajoute automatiquement).")));
    }
}

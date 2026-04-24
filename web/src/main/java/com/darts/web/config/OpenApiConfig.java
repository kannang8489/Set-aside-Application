package com.darts.web.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI configuration.
 *
 * <p>Exposes Swagger UI at {@code /swagger-ui.html} and the raw OpenAPI
 * JSON spec at {@code /v3/api-docs}.  A Bearer-token security scheme is
 * registered globally so every protected endpoint shows an "Authorize"
 * button in the UI.
 *
 * <p>URL is governed by {@code springdoc.*} properties in
 * {@code application.properties}.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    /**
     * Builds the OpenAPI metadata bean consumed by SpringDoc to generate
     * the spec and power the Swagger UI.
     *
     * @return fully configured {@link OpenAPI} instance
     */
    @Bean
    public OpenAPI setAsideOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, jwtSecurityScheme()));
    }

    // -----------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------

    private Info apiInfo() {
        return new Info()
                .title("Set-Aside Application API")
                .description(
                        "REST API for the FHLB Set-Aside Application. "
                        + "All protected endpoints require a Bearer JWT obtained from "
                        + "POST /api/v1/auth/login.")
                .version("v1")
                .contact(new Contact()
                        .name("DARTS Team")
                        .email("darts-support@example.com"))
                .license(new License()
                        .name("Proprietary")
                        .url("https://example.com/license"));
    }

    private SecurityScheme jwtSecurityScheme() {
        return new SecurityScheme()
                .name(SECURITY_SCHEME_NAME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description(
                        "Paste the JWT from the /api/v1/auth/login response. "
                        + "Example: \"eyJhbGci...\"");
    }
}

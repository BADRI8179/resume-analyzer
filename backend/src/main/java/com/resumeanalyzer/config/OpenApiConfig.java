package com.resumeanalyzer.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI resumeAnalyzerOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Resume Analyzer API")
                        .version("1.0.0")
                        .description("Register/login for a JWT, then submit resume text or a PDF/DOCX file " +
                                "for AI-driven feedback plus a deterministic keyword-match score. " +
                                "Click \"Authorize\" below and paste a JWT (from /api/auth/login or /api/auth/register) " +
                                "to try protected endpoints directly from this page."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .name(BEARER_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}

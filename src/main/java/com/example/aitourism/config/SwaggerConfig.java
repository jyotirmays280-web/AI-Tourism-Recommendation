package com.example.aitourism.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Application Layer.
 * Generates the OpenAPI spec backing docs/api-contract.md and the
 * /swagger-ui/index.html explorer mentors use to review the API surface
 * (trip preferences, itinerary generation, chat, feedback, insights).
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI tourismPlannerOpenApi() {
        final String apiKeyScheme = "ApiKeyAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("AI Tourism Recommendation & Itinerary Planner API")
                        .description("""
                                Prototype REST API for destination Q&A, personalized itinerary
                                generation, interest-based ranking and Responsible-AI-tagged
                                recommendations. All tourism data is indicative/mock and does
                                not represent real-time availability or an official advisory.
                                """)
                        .version("v0.1")
                        .contact(new Contact().name("Tourism Planner Pod")))
                .addSecurityItem(new SecurityRequirement().addList(apiKeyScheme))
                .schemaRequirement(apiKeyScheme, new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.HEADER)
                        .name("X-API-KEY"));
    }
}

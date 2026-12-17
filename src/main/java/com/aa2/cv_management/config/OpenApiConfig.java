package com.aa2.cv_management.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration de Swagger UI, disponible sur {@code /swagger-ui.html}.
 * Le bouton « Authorize » attend le jeton renvoyé par {@code POST /api/auth/login}.
 */
@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI cvManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("CV Management API")
                        .version("1.0")
                        .description("Annuaire de CV : consultation libre, gestion de son CV et ajout de "
                                + "personnes par cooptation."))
                .components(new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }

    /**
     * Ajoute les réponses d'erreur communes à chaque endpoint concerné,
     * pour ne pas les répéter dans tous les contrôleurs.
     */
    @Bean
    public OperationCustomizer commonErrorResponses() {
        return (operation, handlerMethod) -> {
            ApiResponses responses = operation.getResponses();
            if (operation.getRequestBody() != null) {
                responses.putIfAbsent("400", response("Données invalides, détaillées champ par champ dans errors."));
            }
            if (operation.getSecurity() != null) {
                responses.putIfAbsent("401", response("Jeton absent, invalide ou expiré."));
                responses.putIfAbsent("403", response(
                        "Opération interdite : ressource d'une autre personne ou mot de passe provisoire à changer."));
            }
            if (operation.getParameters() != null
                    && operation.getParameters().stream().map(Parameter::getIn).anyMatch("path"::equals)) {
                responses.putIfAbsent("404", response("Personne ou activité introuvable."));
            }
            return operation;
        };
    }

    private static ApiResponse response(String description) {
        return new ApiResponse().description(description);
    }
}

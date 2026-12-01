package com.codecraft.bevtrace.platform.shared.infrastructure.documentation.openapi.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.codecraft.bevtrace.platform.shared.interfaces.rest.resources.ErrorResource;

@Configuration
public class OpenApiConfiguration {

    /**
     * How to use the API, shown at the top of Swagger UI.
     */
    private static final String USAGE = """


            ## How to use this API
            1. **Sign in** with `POST /api/v1/authentication/tokens` (section *IAM - Authentication*) and copy the `token` of the response.

            2. Press **Authorize** and paste the token. Every protected endpoint sends it as `Authorization: Bearer <token>`.

            3. Endpoints without a lock are public: sign in, sign up, roles and subscription plans.

            ## Conventions
            - Resources are plural nouns (`/batches`, `/dispatch-orders`) and every route starts with `/api/v1`.

            - Commands on a resource are sub-resources created with `POST`, for example `POST /dispatch-orders/{id}/departures`.

            - Actions that only change one field use `PATCH`, for example `PATCH /notifications/{id}/read-receipts`.

            - List endpoints accept `?field=value` filters plus `_sort`, `_order` and `_limit`.

            - Dates use ISO-8601: `yyyy-MM-dd` for days and UTC instants for moments.

            ## Roles
            - `ROLE_ADMIN`: full access.

            - `ROLE_LOGISTICS_MANAGER`: plans dispatches and manages products, announced batches and alert rules.

            - `ROLE_WAREHOUSE_OPERATOR`: validates the cargo loaded in the vehicles. Any signed-in user can also receive batches and report waste.

            ## Errors
            Every error returns `{ "code", "message", "details" }`: 400 invalid request, 401 no session,
            403 role not allowed, 404 resource not found, 409 duplicated data, 422 business rule violated.
            """;

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${documentation.application.description}")
    private String applicationDescription;

    @Value("${documentation.application.version}")
    private String applicationVersion;

    @Bean
    public OpenAPI BevTracePlatformOpenApi() {

        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title(applicationName)
                        .description(applicationDescription + USAGE)
                        .version(applicationVersion)
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .addSecurityItem(new SecurityRequirement()
                        .addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(
                                securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT returned by POST /api/v1/authentication/tokens.")
                        )
                        .addSchemas("ErrorResource", ModelConverters.getInstance()
                                .readAllAsResolvedSchema(ErrorResource.class).schema
                                .description("Error returned by every endpoint when a request fails.")));
    }
}
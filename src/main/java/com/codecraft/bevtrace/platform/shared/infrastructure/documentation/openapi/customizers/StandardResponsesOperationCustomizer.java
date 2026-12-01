package com.codecraft.bevtrace.platform.shared.infrastructure.documentation.openapi.customizers;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.method.HandlerMethod;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Documents the responses and parameters that every REST operation shares.
 *
 * <p>It only changes the generated OpenAPI document: the controllers and their behavior stay the same.
 * Error responses are derived from the operation itself, so they stay in sync with the code:</p>
 * <ul>
 *     <li>400 when the operation receives a body or parameters that can fail validation.</li>
 *     <li>401 when the operation requires a session ({@code @PreAuthorize}); public operations lose the lock icon.</li>
 *     <li>403 when the operation is limited to some roles.</li>
 *     <li>404 when the operation works on a resource identified by {@code {id}}.</li>
 *     <li>409 when the operation creates a resource that may already exist.</li>
 *     <li>422 when the operation changes data and a business rule may reject it.</li>
 * </ul>
 */
@Component
public class StandardResponsesOperationCustomizer implements OperationCustomizer {

    private static final String JSON = org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {
        var preAuthorize = preAuthorizeOf(handlerMethod);
        var secured = preAuthorize != null;
        var roleRestricted = secured && (preAuthorize.contains("Authority") || preAuthorize.contains("Role"));
        var parameters = Arrays.asList(handlerMethod.getMethodParameters());
        var hasBody = parameters.stream().anyMatch(p -> p.hasParameterAnnotation(RequestBody.class));
        var hasId = parameters.stream().anyMatch(p -> p.hasParameterAnnotation(PathVariable.class));
        var isQuery = handlerMethod.hasMethodAnnotation(GetMapping.class);
        var hasFilters = parameters.stream().anyMatch(p -> MultiValueMap.class.isAssignableFrom(p.getParameterType()));

        if (hasFilters) {
            documentListParameters(operation);
        }
        documentIdParameter(operation);

        var responses = operation.getResponses() == null ? new ApiResponses() : operation.getResponses();
        var creates = responses.containsKey("201");
        if (hasBody || hasId || (operation.getParameters() != null && !operation.getParameters().isEmpty())) {
            addError(responses, "400", "The request is not valid: a field is missing, has a wrong format or is out of range. "
                    + "`details` lists every invalid field.");
        }
        if (secured) {
            addError(responses, "401", "There is no valid session. Sign in with POST /api/v1/authentication/tokens "
                    + "and send the token with the Authorize button.");
        } else {
            operation.setSecurity(List.of());
        }
        if (roleRestricted) {
            addError(responses, "403", "The role of the user cannot use this operation.");
        }
        if (hasId) {
            addError(responses, "404", "There is no resource with that id.");
        }
        if (creates) {
            addError(responses, "409", "The resource already exists (for example, a duplicated code or e-mail).");
        }
        if (!isQuery) {
            addError(responses, "422", "A business rule rejected the operation; `message` explains which one.");
        }
        operation.setResponses(responses);
        return operation;
    }

    private static String preAuthorizeOf(HandlerMethod handlerMethod) {
        var onMethod = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), PreAuthorize.class);
        if (onMethod != null) {
            return onMethod.value();
        }
        var onType = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(), PreAuthorize.class);
        return onType == null ? null : onType.value();
    }

    private static void addError(ApiResponses responses, String code, String description) {
        if (responses.containsKey(code)) {
            return;
        }
        responses.addApiResponse(code, new ApiResponse().description(description)
                .content(new Content().addMediaType(JSON, new MediaType().schema(errorSchema()))));
    }

    private static Schema<?> errorSchema() {
        return new Schema<>().$ref("#/components/schemas/ErrorResource");
    }

    /**
     * Replaces the generic filter map of the list operations with the documented query parameters.
     */
    private static void documentListParameters(Operation operation) {
        var current = operation.getParameters() == null ? new ArrayList<Parameter>() : new ArrayList<>(operation.getParameters());
        current.removeIf(p -> "params".equals(p.getName()));
        current.add(new Parameter().in("query").name("_sort").required(false)
                .description("Field used to sort the results.").example("id").schema(new StringSchema()));
        current.add(new Parameter().in("query").name("_order").required(false)
                .description("Sort direction: asc or desc (asc by default).").example("asc")
                .schema(new StringSchema()._enum(List.of("asc", "desc"))));
        current.add(new Parameter().in("query").name("_limit").required(false)
                .description("Maximum number of results.").example(20).schema(new IntegerSchema().minimum(java.math.BigDecimal.ONE)));
        operation.setParameters(current);
        var filters = "Filter by any field of the resource with `?field=value`; repeat the parameter to match several values "
                + "(for example `?status=AVAILABLE&status=EXPECTED`).";
        var description = operation.getDescription();
        if (description == null || !description.contains("field=value")) {
            operation.setDescription(description == null ? filters : description + "\n\n" + filters);
        }
    }

    private static void documentIdParameter(Operation operation) {
        if (operation.getParameters() == null) {
            return;
        }
        operation.getParameters().stream()
                .filter(p -> "path".equals(p.getIn()) && "id".equals(p.getName()) && p.getDescription() == null)
                .forEach(p -> p.description("Identifier of the resource.").example(1));
    }
}

package com.codecraft.bevtrace.platform.dispatch.interfaces.rest;

import com.codecraft.bevtrace.platform.dispatch.application.queryservices.TransportVehicleQueryService;
import com.codecraft.bevtrace.platform.dispatch.domain.model.queries.GetTransportVehicleByIdQuery;
import com.codecraft.bevtrace.platform.dispatch.domain.model.queries.GetAllTransportVehiclesQuery;
import com.codecraft.bevtrace.platform.dispatch.interfaces.rest.resources.TransportVehicleResource;
import com.codecraft.bevtrace.platform.dispatch.interfaces.rest.transform.TransportVehicleResourceFromEntityAssembler;
import com.codecraft.bevtrace.platform.shared.application.result.ApplicationError;
import com.codecraft.bevtrace.platform.shared.interfaces.rest.transform.ErrorResponseAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Endpoints of the transport vehicles resource.
 */
@RestController
@RequestMapping(value = "/api/v1/vehicles", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Dispatch - Transport Vehicles", description = "Fleet of vehicles with their capacity and availability.")
public class TransportVehiclesController {

    private final TransportVehicleQueryService queryService;

    public TransportVehiclesController(TransportVehicleQueryService queryService) {
        this.queryService = queryService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    @Operation(summary = "List transport vehicles",
            description = "Filter with ?field=value (repeat for IN), sort with _sort and _order, cap with _limit.")
    public ResponseEntity<List<TransportVehicleResource>> getAll(@RequestParam MultiValueMap<String, String> params) {
        var filters = new HashMap<String, List<String>>();
        params.forEach(filters::put);
        var query = new GetAllTransportVehiclesQuery(filters, params.getFirst("_sort"), params.getFirst("_order"),
                params.getFirst("_limit") == null ? null : Integer.valueOf(params.getFirst("_limit")));
        var resources = queryService.handle(query).stream()
                .map(TransportVehicleResourceFromEntityAssembler::toResourceFromEntity).toList();
        return ResponseEntity.ok(resources);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    @Operation(summary = "Get a transport vehicle by id")
    @ApiResponse(responseCode = "200", description = "The transport vehicle was found",
            content = @Content(schema = @Schema(implementation = TransportVehicleResource.class)))
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return queryService.handle(new GetTransportVehicleByIdQuery(id))
                .<ResponseEntity<?>>map(e -> ResponseEntity.ok(TransportVehicleResourceFromEntityAssembler.toResourceFromEntity(e)))
                .orElseGet(() -> ErrorResponseAssembler.toErrorResponseFromApplicationError(
                        ApplicationError.notFound("TransportVehicle", id)));
    }
}

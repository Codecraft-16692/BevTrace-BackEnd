package com.codecraft.bevtrace.platform.telemetry.interfaces.rest;

import com.codecraft.bevtrace.platform.telemetry.application.queryservices.LocationStreamQueryService;
import com.codecraft.bevtrace.platform.telemetry.domain.model.queries.GetLocationStreamByIdQuery;
import com.codecraft.bevtrace.platform.telemetry.domain.model.queries.GetAllLocationStreamsQuery;
import com.codecraft.bevtrace.platform.telemetry.interfaces.rest.resources.LocationStreamResource;
import com.codecraft.bevtrace.platform.telemetry.interfaces.rest.transform.LocationStreamResourceFromEntityAssembler;
import com.codecraft.bevtrace.platform.shared.application.result.ApplicationError;
import com.codecraft.bevtrace.platform.shared.interfaces.rest.transform.ErrorResponseAssembler;
import com.codecraft.bevtrace.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.codecraft.bevtrace.platform.telemetry.interfaces.rest.transform.TelemetryCommandFromResourceAssembler;
import com.codecraft.bevtrace.platform.telemetry.application.commandservices.LocationStreamCommandService;
import com.codecraft.bevtrace.platform.telemetry.interfaces.rest.resources.RecordReadingResource;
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
 * Endpoints of the location streams resource.
 */
@RestController
@RequestMapping(value = "/api/v1/location-streams", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Telemetry - Location Streams", description = "GPS and temperature readings sent by the devices.")
public class LocationStreamsController {

    private final LocationStreamQueryService queryService;
    private final LocationStreamCommandService commandService;

    public LocationStreamsController(LocationStreamQueryService queryService, LocationStreamCommandService commandService) {
        this.queryService = queryService;
        this.commandService = commandService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    @Operation(summary = "List location streams",
            description = "Filter with ?field=value (repeat for IN), sort with _sort and _order, cap with _limit.")
    public ResponseEntity<List<LocationStreamResource>> getAll(@RequestParam MultiValueMap<String, String> params) {
        var filters = new HashMap<String, List<String>>();
        params.forEach(filters::put);
        var query = new GetAllLocationStreamsQuery(filters, params.getFirst("_sort"), params.getFirst("_order"),
                params.getFirst("_limit") == null ? null : Integer.valueOf(params.getFirst("_limit")));
        var resources = queryService.handle(query).stream()
                .map(LocationStreamResourceFromEntityAssembler::toResourceFromEntity).toList();
        return ResponseEntity.ok(resources);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    @Operation(summary = "Get a location stream by id")
    @ApiResponse(responseCode = "200", description = "The location stream was found",
            content = @Content(schema = @Schema(implementation = LocationStreamResource.class)))
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return queryService.handle(new GetLocationStreamByIdQuery(id))
                .<ResponseEntity<?>>map(e -> ResponseEntity.ok(LocationStreamResourceFromEntityAssembler.toResourceFromEntity(e)))
                .orElseGet(() -> ErrorResponseAssembler.toErrorResponseFromApplicationError(
                        ApplicationError.notFound("LocationStream", id)));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    @Operation(summary = "Ingest a device reading",
            description = "Used by the IoT gateway (service account with the administrator role). Reconnects the device "
                    + "and moves the shipment it follows.")
    @ApiResponse(responseCode = "201", description = "The location stream was created",
            content = @Content(schema = @Schema(implementation = LocationStreamResource.class)))
    public ResponseEntity<?> ingest(@Valid @RequestBody RecordReadingResource resource) {
        var result = commandService.handle(TelemetryCommandFromResourceAssembler.toCommandFromResource(resource));
        return ResponseEntityAssembler.toResponseEntityFromResult(result,
                LocationStreamResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }
}

package com.codecraft.bevtrace.platform.inventory.interfaces.rest;

import com.codecraft.bevtrace.platform.inventory.application.queryservices.InventoryDiscrepancyQueryService;
import com.codecraft.bevtrace.platform.inventory.domain.model.queries.GetInventoryDiscrepancyByIdQuery;
import com.codecraft.bevtrace.platform.inventory.domain.model.queries.GetAllInventoryDiscrepanciesQuery;
import com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources.InventoryDiscrepancyResource;
import com.codecraft.bevtrace.platform.inventory.interfaces.rest.transform.InventoryDiscrepancyResourceFromEntityAssembler;
import com.codecraft.bevtrace.platform.shared.application.result.ApplicationError;
import com.codecraft.bevtrace.platform.shared.interfaces.rest.transform.ErrorResponseAssembler;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import com.codecraft.bevtrace.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import com.codecraft.bevtrace.platform.iam.interfaces.acl.IamContextFacade;
import org.springframework.web.bind.annotation.PathVariable;
import com.codecraft.bevtrace.platform.inventory.application.commandservices.InventoryDiscrepancyCommandService;
import com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources.ResolveDiscrepancyResource;
import com.codecraft.bevtrace.platform.inventory.interfaces.rest.transform.InventoryDiscrepancyCommandFromResourceAssembler;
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
 * Endpoints of the inventory discrepancies resource.
 */
@RestController
@RequestMapping(value = "/api/v1/inventory-discrepancies", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Inventory - Inventory Discrepancies", description = "Differences between the physical count and the system stock.")
public class InventoryDiscrepanciesController {

    private final InventoryDiscrepancyQueryService queryService;
    private final InventoryDiscrepancyCommandService commandService;

    public InventoryDiscrepanciesController(InventoryDiscrepancyQueryService queryService, InventoryDiscrepancyCommandService commandService) {
        this.queryService = queryService;
        this.commandService = commandService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    @Operation(summary = "List inventory discrepancies",
            description = "Filter with ?field=value (repeat for IN), sort with _sort and _order, cap with _limit.")
    public ResponseEntity<List<InventoryDiscrepancyResource>> getAll(@RequestParam MultiValueMap<String, String> params) {
        var filters = new HashMap<String, List<String>>();
        params.forEach(filters::put);
        var query = new GetAllInventoryDiscrepanciesQuery(filters, params.getFirst("_sort"), params.getFirst("_order"),
                params.getFirst("_limit") == null ? null : Integer.valueOf(params.getFirst("_limit")));
        var resources = queryService.handle(query).stream()
                .map(InventoryDiscrepancyResourceFromEntityAssembler::toResourceFromEntity).toList();
        return ResponseEntity.ok(resources);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    @Operation(summary = "Get an inventory discrepancy by id")
    @ApiResponse(responseCode = "200", description = "The inventory discrepancy was found",
            content = @Content(schema = @Schema(implementation = InventoryDiscrepancyResource.class)))
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return queryService.handle(new GetInventoryDiscrepancyByIdQuery(id))
                .<ResponseEntity<?>>map(e -> ResponseEntity.ok(InventoryDiscrepancyResourceFromEntityAssembler.toResourceFromEntity(e)))
                .orElseGet(() -> ErrorResponseAssembler.toErrorResponseFromApplicationError(
                        ApplicationError.notFound("InventoryDiscrepancy", id)));
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_LOGISTICS_MANAGER')")
    @PostMapping("/{id}/resolutions")
    @Operation(summary = "Resolve a discrepancy", description = "Adjusts the batch stock to the counted units.")
    @ApiResponse(responseCode = "200", description = "The operation was applied; returns the updated inventory discrepancy",
            content = @Content(schema = @Schema(implementation = InventoryDiscrepancyResource.class)))
    public ResponseEntity<?> resolve(@PathVariable Long id, @Valid @RequestBody ResolveDiscrepancyResource resource) {
        var result = commandService.handle(
                InventoryDiscrepancyCommandFromResourceAssembler.toCommandFromResource(id, resource));
        return ResponseEntityAssembler.toResponseEntityFromResult(result,
                InventoryDiscrepancyResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }
}

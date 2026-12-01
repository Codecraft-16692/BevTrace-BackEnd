package com.codecraft.bevtrace.platform.inventory.interfaces.rest;

import com.codecraft.bevtrace.platform.inventory.application.queryservices.ProductQueryService;
import com.codecraft.bevtrace.platform.inventory.domain.model.queries.GetProductByIdQuery;
import com.codecraft.bevtrace.platform.inventory.domain.model.queries.GetAllProductsQuery;
import com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources.ProductResource;
import com.codecraft.bevtrace.platform.inventory.interfaces.rest.transform.ProductResourceFromEntityAssembler;
import com.codecraft.bevtrace.platform.shared.application.result.ApplicationError;
import com.codecraft.bevtrace.platform.shared.interfaces.rest.transform.ErrorResponseAssembler;
import com.codecraft.bevtrace.platform.inventory.application.commandservices.ProductCommandService;
import com.codecraft.bevtrace.platform.inventory.domain.model.commands.RegisterProductCommand;
import com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources.RegisterProductResource;
import com.codecraft.bevtrace.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
 * Endpoints of the products resource.
 */
@RestController
@RequestMapping(value = "/api/v1/products", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Inventory - Products", description = "Catalogue of beverages handled by the warehouse.")
public class ProductsController {

    private final ProductQueryService queryService;
    private final ProductCommandService commandService;

    public ProductsController(ProductQueryService queryService, ProductCommandService commandService) {
        this.queryService = queryService;
        this.commandService = commandService;
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_LOGISTICS_MANAGER')")
    @PostMapping
    @Operation(summary = "Add a product to the catalogue",
            description = "The logistics manager registers the products manually; stock only appears when batches are received.")
    @ApiResponse(responseCode = "201", description = "The product was created",
            content = @Content(schema = @Schema(implementation = ProductResource.class)))
    public ResponseEntity<?> register(@Valid @RequestBody RegisterProductResource resource) {
        var command = new RegisterProductCommand(resource.skuCode(), resource.name(), resource.category(),
                resource.volumeMl(), resource.packagingType());
        return ResponseEntityAssembler.toResponseEntityFromResult(commandService.handle(command),
                ProductResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    @Operation(summary = "List products",
            description = "Filter with ?field=value (repeat for IN), sort with _sort and _order, cap with _limit.")
    public ResponseEntity<List<ProductResource>> getAll(@RequestParam MultiValueMap<String, String> params) {
        var filters = new HashMap<String, List<String>>();
        params.forEach(filters::put);
        var query = new GetAllProductsQuery(filters, params.getFirst("_sort"), params.getFirst("_order"),
                params.getFirst("_limit") == null ? null : Integer.valueOf(params.getFirst("_limit")));
        var resources = queryService.handle(query).stream()
                .map(ProductResourceFromEntityAssembler::toResourceFromEntity).toList();
        return ResponseEntity.ok(resources);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    @Operation(summary = "Get a product by id")
    @ApiResponse(responseCode = "200", description = "The product was found",
            content = @Content(schema = @Schema(implementation = ProductResource.class)))
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return queryService.handle(new GetProductByIdQuery(id))
                .<ResponseEntity<?>>map(e -> ResponseEntity.ok(ProductResourceFromEntityAssembler.toResourceFromEntity(e)))
                .orElseGet(() -> ErrorResponseAssembler.toErrorResponseFromApplicationError(
                        ApplicationError.notFound("Product", id)));
    }
}

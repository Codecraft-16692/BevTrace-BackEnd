package com.codecraft.bevtrace.platform.analytics.interfaces.rest;

import com.codecraft.bevtrace.platform.analytics.application.queryservices.IndicatorQueryService;
import com.codecraft.bevtrace.platform.analytics.domain.model.queries.GetIndicatorsQuery;
import com.codecraft.bevtrace.platform.analytics.interfaces.rest.resources.IndicatorsResource;
import com.codecraft.bevtrace.platform.analytics.interfaces.rest.transform.IndicatorsResourceFromValueObjectAssembler;
import com.codecraft.bevtrace.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Indicators of a period, computed on the server.
 */
@RestController
@RequestMapping(value = "/api/v1/indicators", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Analytics - Indicators", description = "Logistics KPIs calculated on demand: OTIF, fill rate, ERI, inventory rotation and shrinkage.")
public class IndicatorsController {

    private final IndicatorQueryService queryService;

    public IndicatorsController(IndicatorQueryService queryService) {
        this.queryService = queryService;
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_LOGISTICS_MANAGER')")
    @GetMapping
    @Operation(summary = "Compute the indicators of a period",
            description = "Calculates OTIF, fill rate, ERI, inventory rotation and shrinkage from the operations between periodStart and periodEnd (both included).")
    @ApiResponse(responseCode = "200", description = "The indicators of the period",
            content = @Content(schema = @Schema(implementation = IndicatorsResource.class)))
    public ResponseEntity<?> getIndicators(
            @Parameter(description = "First day of the period (yyyy-MM-dd)", example = "2026-11-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @Parameter(description = "Last day of the period (yyyy-MM-dd)", example = "2026-11-30")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        return ResponseEntityAssembler.toResponseEntityFromResult(
                queryService.handle(new GetIndicatorsQuery(periodStart, periodEnd)), IndicatorsResourceFromValueObjectAssembler::toResourceFromValueObject, HttpStatus.OK);
    }
}
